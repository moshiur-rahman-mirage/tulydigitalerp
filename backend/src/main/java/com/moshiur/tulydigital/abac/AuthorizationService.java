package com.moshiur.tulydigital.abac;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorizationService {
    @Autowired
    private RolePermitRepository rolePermitRepository;


    public Long getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Debugging: print the authentication object to check if it's available
        System.out.println("Authentication: " + authentication);

        if (authentication != null && authentication.getPrincipal() != null) {
            // Debugging: print the authorities
            System.out.println("Authorities: " + authentication.getAuthorities());

            return (Long) authentication.getAuthorities().stream()
                    .findFirst()
                    .map(authority -> {
                        // Debugging: print the authority before parsing
                        System.out.println("Authority: " + authority.getAuthority());
                        return Long.parseLong(authority.getAuthority().replace("ROLE_", ""));
                    })
                    .orElse(null);
        }

        // Debugging: print when no role is found or user is not authenticated
        System.out.println("No authentication or principal found.");
        return null; // Return null if not authenticated or no role found
    }

    public boolean hasPermission(Long roleId, String resource, String action) {
        System.out.println(roleId);
        System.out.println(resource);
        System.out.println(action);
        List<RolePermit> permissions = rolePermitRepository.findByRoleId(roleId);

        for (RolePermit permit : permissions) {
            if (permit.getResourceName().equalsIgnoreCase(resource)) {
                System.out.println(permit.getResourceName().equalsIgnoreCase(resource));
                System.out.println("--------");
                System.out.println(permit.isCanView());
                switch (action.toLowerCase()) {
                    case "add":
                        return permit.isCanAdd();
                    case "update":
                        return permit.isCanUpdate();
                    case "delete":
                        return permit.isCanDelete();
                    case "view":
                        return permit.isCanView();
                    default:
                        return false;
                }
            }
        }
        return false;
    }
}
