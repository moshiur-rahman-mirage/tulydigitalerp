package com.moshiur.tulydigital.identity.access;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Roles, role permissions and per-user permission overrides. */
@Service
public class AccessControlService {

    private final RoleRepository roleRepository;
    private final RolePermitRepository rolePermitRepository;
    private final UserPermitRepository userPermitRepository;

    public AccessControlService(RoleRepository roleRepository, RolePermitRepository rolePermitRepository,
                                UserPermitRepository userPermitRepository) {
        this.roleRepository = roleRepository;
        this.rolePermitRepository = rolePermitRepository;
        this.userPermitRepository = userPermitRepository;
    }

    // ---------------------------------------------------------------- roles

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Optional<Role> findRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    /** Adds a role; empty when a role with that name already exists. */
    @Transactional
    public Optional<Role> addRole(Role role) {
        if (roleRepository.findByName(role.getName()).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(roleRepository.save(role));
    }

    @Transactional
    public Optional<Role> renameRole(Long id, Role roleDetails) {
        return roleRepository.findById(id).map(existingRole -> {
            existingRole.setName(roleDetails.getName());
            return roleRepository.save(existingRole);
        });
    }

    /** Deletes a role by name; false when it does not exist. */
    @Transactional
    public boolean deleteRole(String name) {
        return roleRepository.findByName(name).map(role -> {
            roleRepository.delete(role);
            return true;
        }).orElse(false);
    }

    // ---------------------------------------------------------------- role permissions

    public List<RolePermit> getAllRolePermits() {
        return rolePermitRepository.findAll();
    }

    public Optional<RolePermit> findRolePermit(Long id) {
        return rolePermitRepository.findById(id);
    }

    public List<RolePermit> findRolePermitsByRole(Long roleId) {
        return rolePermitRepository.findByRoleId(roleId);
    }

    @Transactional
    public RolePermit addRolePermit(RolePermit rolePermit) {
        return rolePermitRepository.save(rolePermit);
    }

    @Transactional
    public Optional<RolePermit> updateRolePermit(Long id, RolePermit details) {
        return rolePermitRepository.findById(id).map(existing -> {
            existing.setResourceName(details.getResourceName());
            existing.setRoleId(details.getRoleId());
            existing.setCanAdd(details.isCanAdd());
            existing.setCanUpdate(details.isCanUpdate());
            existing.setCanDelete(details.isCanDelete());
            existing.setCanView(details.isCanView());
            existing.setCanViewReport(details.isCanViewReport());
            return rolePermitRepository.save(existing);
        });
    }

    /** Deletes a role permission; false when it does not exist. */
    @Transactional
    public boolean deleteRolePermit(Long id) {
        return rolePermitRepository.findById(id).map(rolePermit -> {
            rolePermitRepository.delete(rolePermit);
            return true;
        }).orElse(false);
    }

    // ---------------------------------------------------------------- user permission overrides

    /** Creates or replaces a user's permissions on a resource. */
    @Transactional
    public UserPermits assignUserPermission(String zemail, String resourceName, UserPermissionRequest request) {
        UserPermits permit = userPermitRepository.findByZemailAndResourceName(zemail, resourceName).orElseGet(() -> {
            UserPermits created = new UserPermits();
            created.setZemail(zemail);
            created.setResourceName(resourceName);
            return created;
        });
        permit.setCanAdd(request.isCanAdd());
        permit.setCanUpdate(request.isCanUpdate());
        permit.setCanDelete(request.isCanDelete());
        permit.setCanView(request.isCanView());
        permit.setCanViewReport(request.isCanViewReport());
        return userPermitRepository.save(permit);
    }

    @Transactional
    public void revokeUserPermission(String zemail, String resourceName) {
        userPermitRepository.deleteByZemailAndResourceName(zemail, resourceName);
    }
}
