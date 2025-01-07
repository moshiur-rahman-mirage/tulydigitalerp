package com.moshiur.tulydigital.QueryLog;


import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class QueryLoggingAspect {

    @Autowired
    private QueryLogRepository queryLogRepository;

    @Autowired
    private HttpServletRequest request;




    @Around("execution(* com.moshiur.tulydigital.repository.*.*(..)) || execution(* com.moshiur.tulydigital.service.*.*(..)) ")
    public Object logQuery(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String apiEndpoint = request.getRequestURI();
        String httpMethod = request.getMethod();
        String ipAddress = getClientIpAddress(request);
        boolean success = true; // Flag to indicate success or failure
        String errorMessage = null; // Store error message if any exception occurs
        String userId = getCurrentUsername();
        Object result = null;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            if (!"GET".equals(httpMethod)) {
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
                queryLog.setUsername(userId);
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

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            System.out.println("Authentication: " + authentication);
            System.out.println("Authorities: " + authentication.getAuthorities());
            if (!(authentication instanceof AnonymousAuthenticationToken)) {
                return authentication.getName();
            } else {
                System.out.println("User is anonymous");
            }
        } else {
            System.out.println("No authentication found");
        }
        return "anonymous";
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        return ipAddress;
    }
}