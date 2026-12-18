package com.moshiur.tulydigital.identity.access;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {


      private final AuthorizationService authorizationService;

    public CustomPermissionEvaluator( AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }


    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (targetDomainObject instanceof String && permission instanceof String) {
            Long userRole = authorizationService.getCurrentUserRole();
            return authorizationService.checkRolePermission(userRole, (String) targetDomainObject, (String) permission);
        }
        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return false;
    }


}

