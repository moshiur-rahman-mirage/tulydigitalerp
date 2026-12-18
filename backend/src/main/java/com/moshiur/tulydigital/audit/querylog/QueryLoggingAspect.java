package com.moshiur.tulydigital.audit.querylog;

import com.moshiur.tulydigital.audit.config.AuditProperties;
import com.moshiur.tulydigital.shared.security.CurrentUser;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Records service and repository calls made by non-GET requests in the {@code audittrail} table
 * when {@code save.audit.log=true}.
 *
 * <p>The audit row is written in its own transaction, and a failure to write it is logged and
 * ignored, so auditing can never fail a business call or hide its original exception.
 */
@Aspect
@Component
public class QueryLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(QueryLoggingAspect.class);
    private static final int MAX_SHORT_TEXT = 255;

    private final QueryLogRepository queryLogRepository;
    private final AuditProperties auditProperties;
    private final TransactionTemplate auditTransaction;

    public QueryLoggingAspect(QueryLogRepository queryLogRepository, AuditProperties auditProperties,
                              PlatformTransactionManager transactionManager) {
        this.queryLogRepository = queryLogRepository;
        this.auditProperties = auditProperties;
        this.auditTransaction = new TransactionTemplate(transactionManager);
        this.auditTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Around("execution(* com.moshiur.tulydigital..repository.*.*(..)) || execution(* com.moshiur.tulydigital..service.*.*(..))")
    public Object logQuery(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = currentRequest();
        String httpMethod = request != null ? request.getMethod() : "N/A";
        if ("GET".equals(httpMethod) || !auditProperties.isLog()) {
            return joinPoint.proceed();
        }

        long startTime = System.currentTimeMillis();
        boolean success = true;
        String errorMessage = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            errorMessage = e.getClass().getSimpleName() + ": " + e.getMessage();
            throw e;
        } finally {
            QueryLog queryLog = new QueryLog();
            queryLog.setQuery(truncate(joinPoint.getSignature().toShortString()));
            queryLog.setParameters(describeArguments(joinPoint));
            queryLog.setExecutionTime(System.currentTimeMillis() - startTime);
            queryLog.setTimestamp(LocalDateTime.now());
            queryLog.setEndpoint(truncate(request != null ? request.getRequestURI() : "N/A"));
            queryLog.setMethod(httpMethod);
            queryLog.setIp(truncate(getClientIpAddress(request)));
            queryLog.setSuccess(success);
            queryLog.setUsername(truncate(CurrentUser.username()));
            queryLog.setError(errorMessage);
            save(queryLog);
        }
    }

    private void save(QueryLog queryLog) {
        try {
            auditTransaction.executeWithoutResult(status -> queryLogRepository.save(queryLog));
        } catch (RuntimeException e) {
            log.warn("Could not write audit trail entry for {}: {}", queryLog.getQuery(), e.toString());
        }
    }

    private static HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    /** Argument values, with anything whose parameter name mentions a password or secret masked. */
    private static String describeArguments(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String[] names = joinPoint.getSignature() instanceof CodeSignature signature ? signature.getParameterNames() : null;
        StringBuilder parameters = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            String name = names != null && i < names.length ? names[i] : "arg" + i;
            String lower = name.toLowerCase(Locale.ROOT);
            boolean sensitive = lower.contains("password") || lower.contains("secret") || lower.contains("token");
            parameters.append(name).append('=').append(sensitive ? "***" : String.valueOf(args[i])).append(", ");
        }
        return parameters.toString();
    }

    private static String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "N/A";
        }
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            return request.getRemoteAddr();
        }
        return ipAddress.split(",")[0].trim();
    }

    private static String truncate(String value) {
        return value != null && value.length() > MAX_SHORT_TEXT ? value.substring(0, MAX_SHORT_TEXT) : value;
    }
}
