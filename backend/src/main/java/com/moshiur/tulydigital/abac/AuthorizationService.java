package com.moshiur.tulydigital.abac;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorizationService {
    @Autowired
    private RolePermitRepository rolePermitRepository;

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
