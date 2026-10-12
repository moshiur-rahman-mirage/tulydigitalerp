package com.moshiur.tulydigital.QueryLog;

import com.moshiur.tulydigital.config.properties.AuditProperties;
import com.moshiur.tulydigital.jwt.SecurityConfig;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
public class QueryLoggingAspect {

    private final QueryLogRepository queryLogRepository;
    private final AuditProperties auditProperties;

    public QueryLoggingAspect(QueryLogRepository queryLogRepository, AuditProperties auditProperties) {
        this.queryLogRepository = queryLogRepository;
        this.auditProperties = auditProperties;
    }

    @Around("execution(* com.moshiur.tulydigital.repository.*.*(..)) || execution(* com.moshiur.tulydigital.service.*.*(..))")
    public Object logQuery(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        boolean success = true; // Flag to indicate success or failure
        String errorMessage = null; // Store error message if any exception occurs
        Object result = null;

        // Get request attributes (if available)
        HttpServletRequest request = null;
        String apiEndpoint = "N/A";
        String httpMethod = "N/A";
        String ipAddress = "N/A";

        try {
            // Check if there is an active request
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                request = requestAttributes.getRequest();
                apiEndpoint = request.getRequestURI();
                httpMethod = request.getMethod();
                ipAddress = getClientIpAddress(request);
            }

            // Proceed with the method execution
            result = joinPoint.proceed();
        } catch (Exception e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;

            // Log only for non-GET requests (or modify this condition as needed)
            if (!"GET".equals(httpMethod) && auditProperties.isLog()) {
                String query = joinPoint.getSignature().toShortString();
                String parameters = getParametersAsString(joinPoint.getArgs());

                QueryLog queryLog = new QueryLog();
                queryLog.setQuery(query);
                queryLog.setParameters(parameters);
                queryLog.setExecutionTime(executionTime);
                queryLog.setTimestamp(LocalDateTime.now());
                queryLog.setEndpoint(apiEndpoint);
                queryLog.setMethod(httpMethod);
                queryLog.setIp(ipAddress);
                queryLog.setSuccess(success);
                queryLog.setUsername(SecurityConfig.getCurrentUsername());

                if (!success) {
                    queryLog.setError(errorMessage);
                }

                queryLogRepository.save(queryLog);
            }
        }
        return result;
    }

    private String getParametersAsString(Object[] args) {
        StringBuilder parameters = new StringBuilder();
        for (Object arg : args) {
            parameters.append(arg).append(", ");
        }
        return parameters.toString();
    }

    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "N/A";
        }
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        return ipAddress;
    }
}