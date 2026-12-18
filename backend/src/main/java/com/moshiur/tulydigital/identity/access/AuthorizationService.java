package com.moshiur.tulydigital.identity.access;

import com.moshiur.tulydigital.identity.config.SecurityProperties;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class AuthorizationService {

    private final RolePermitRepository rolePermitRepository;
    private final UserPermitRepository userPermitRepository;
    private final SecurityProperties securityProperties;

    public AuthorizationService(RolePermitRepository rolePermitRepository,
                                UserPermitRepository userPermitRepository,
                                SecurityProperties securityProperties) {
        this.rolePermitRepository = rolePermitRepository;
        this.userPermitRepository = userPermitRepository;
        this.securityProperties = securityProperties;
    }

    /**
     * Check user-specific permission
     */
    private boolean checkUserPermission(String zemail, String resource, String action) {
        if (!securityProperties.isEnabled()) return true; // Allow all when security disabled

        Optional<UserPermits> userPermit = userPermitRepository.findByZemailAndResourceName(zemail, resource);
        if (userPermit.isPresent()) {
            UserPermits permit = userPermit.get();
            switch (action.toLowerCase()) {
                case "add": return permit.isCanAdd();
                case "update": return permit.isCanUpdate();
                case "delete": return permit.isCanDelete();
                case "view": return permit.isCanView();
                case "report": return permit.isCanViewReport();
                default: return false;
            }
        }
        return false;
    }

    /**
     * Get role ID of the current user
     */
    public Long getCurrentUserRole() {
        if (!securityProperties.isEnabled()) return null; // Skip authentication

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            return authentication.getAuthorities().stream()
                    .findFirst()
                    .map(a -> {
                        try {
                            return Long.parseLong(a.getAuthority().replace("ROLE_", ""));
                        } catch (NumberFormatException e) {
                            log.warn("Invalid role format: {}", a.getAuthority(), e);
                            return null;
                        }
                    })
                    .orElse(null);
        }
        return null;
    }

    /**
     * Check if current user has permission
     */
    public boolean hasPermission(Authentication authentication, String resource, String action) {
        if (!securityProperties.isEnabled()) return true; // Bypass all security

        String zemail = getCurrentUserZemail(authentication);
        Long roleId = getCurrentUserRole();

        if (checkUserPermission(zemail, resource, action)) return true;
        return checkRolePermission(roleId, resource, action);
    }

    /**
     * Extract user email/username from Authentication
     */
    private String getCurrentUserZemail(Authentication authentication) {
        if (!securityProperties.isEnabled() || authentication == null || authentication.getPrincipal() == null) {
            return "ANONYMOUS"; // Default fallback
        }
        return authentication.getPrincipal().toString();
    }

    /**
     * Check role-specific permission
     */
    public boolean checkRolePermission(Long roleId, String resource, String action) {
        if (!securityProperties.isEnabled() || roleId == null) return true; // Bypass

        List<RolePermit> permissions = rolePermitRepository.findByRoleId(roleId);
        for (RolePermit permit : permissions) {
            if (permit.getResourceName().equalsIgnoreCase(resource)) {
                switch (action.toLowerCase()) {
                    case "add": return permit.isCanAdd();
                    case "update": return permit.isCanUpdate();
                    case "delete": return permit.isCanDelete();
                    case "view": return permit.isCanView();
                    case "report": return permit.isCanViewReport();
                    default: return false;
                }
            }
        }
        return false;
    }
}
