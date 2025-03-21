package com.moshiur.tulydigital.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Aspect
@Component
public class SearchValidationAspect {

    @Around("execution(* com.moshiur.tulydigital.controller.*.*(..)) && args(searchText, ..)")
    public Object validateSearchText(ProceedingJoinPoint joinPoint, String searchText) throws Throwable {
        if (searchText == null || searchText.trim().length() < 3) {
            return Collections.emptyList();
        }
        return joinPoint.proceed();
    }
}

