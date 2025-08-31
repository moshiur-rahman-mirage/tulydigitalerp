package com.moshiur.tulydigital.abac;//package com.moshiur.tulydigital.abac;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Slf4j
@Service
public class AuthorizationService {
    @Autowired
    private RolePermitRepository rolePermitRepository;
    @Autowired
    private UserPermitRepository userPermitRepository;

    @Value("${security.enabled:true}") // Default to true if property is not set
    private boolean securityEnabled;



    private boolean checkUserPermission(String zemail, String resource, String action) {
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
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Debugging: print the authentication object to check if it's available

        if (authentication != null && authentication.getPrincipal() != null) {
            // Debugging: print the authorities

            return (Long) authentication.getAuthorities().stream()
                    .findFirst()
                    .map(authority -> {
                        // Debugging: print the authority before parsing
                        return Long.parseLong(authority.getAuthority().replace("ROLE_", ""));
                    })
                    .orElse(null);
        }

        // Debugging: print when no role is found or user is not authenticated
        return null; // Return null if not authenticated or no role found
    }

    public boolean hasPermission(Authentication authentication, String resource, String action) {

        Long roleId = getCurrentUserRole();
        String zemail = getCurrentUserZemail(authentication);

        boolean hasUserPermit = checkUserPermission(zemail, resource, action);
        if (securityEnabled){
            return true;
        }
        if (hasUserPermit) return true;


        return checkRolePermission(roleId, resource, action);
    }

    private String getCurrentUserZemail(Authentication authentication) {
        return authentication.getPrincipal().toString(); // Assuming email is the username
    }




    public boolean checkRolePermission(Long roleId, String resource, String action) {
        List<RolePermit> permissions = rolePermitRepository.findByRoleId(roleId);
        for (RolePermit permit : permissions) {
            if (permit.getResourceName().equalsIgnoreCase(resource)) {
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




