package com.moshiur.tulydigital.abac;//package com.moshiur.tulydigital.abac;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthorizationService {
    @Autowired
    private RolePermitRepository rolePermitRepository;
    @Autowired
    private UserPermitRepository userPermitRepository;



    private boolean checkUserPermission(String zemail, String resource, String action) {
        System.out.println("inside check user permission");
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




    public Long getCurrentUserRole() {
        System.out.println("getCurrentUserRole() called!");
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

    public boolean hasPermission(Authentication authentication, String resource, String action) {

        Long roleId = getCurrentUserRole();
        String zemail = getCurrentUserZemail(authentication);

        boolean hasUserPermit = checkUserPermission(zemail, resource, action);
        if (hasUserPermit) return true;


        return checkRolePermission(roleId, resource, action);
    }

    private String getCurrentUserZemail(Authentication authentication) {
        return authentication.getPrincipal().toString(); // Assuming email is the username
    }




    public boolean checkRolePermission(Long roleId, String resource, String action) {
        System.out.println("inside check role permission");
        List<RolePermit> permissions = rolePermitRepository.findByRoleId(roleId);
        System.out.println("Role id is "+roleId);
        System.out.println("Permissions is "+permissions);
        for (RolePermit permit : permissions) {
            if (permit.getResourceName().equalsIgnoreCase(resource)) {
                System.out.println(permit.getResourceName().equalsIgnoreCase(resource));
                System.out.println("--------");
                System.out.println(action);
                System.out.println(permit.isCanUpdate());
                switch (action.toLowerCase()) {
                    case "add":
                        return permit.isCanAdd();
                    case "update":
                        return permit.isCanUpdate();
                    case "delete":
                        return permit.isCanDelete();
                    case "view":
                        return permit.isCanView();
                    case "report":
                        return permit.isCanViewReport();
                    default:
                        return false;
                }
            }
        }
        return false;
    }
}




