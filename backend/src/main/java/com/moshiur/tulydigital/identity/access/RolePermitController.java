package com.moshiur.tulydigital.identity.access;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role-permits")
public class RolePermitController {

    private final AccessControlService accessControl;

    public RolePermitController(AccessControlService accessControl) {
        this.accessControl = accessControl;
    }

    @GetMapping
    public ResponseEntity<List<RolePermit>> getAllRolePermits() {
        return ResponseEntity.ok(accessControl.getAllRolePermits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolePermit> getRolePermitById(@PathVariable Long id) {
        return accessControl.findRolePermit(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RolePermit> addRolePermit(@RequestBody RolePermit rolePermit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accessControl.addRolePermit(rolePermit));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolePermit> updateRolePermit(@PathVariable Long id, @RequestBody RolePermit rolePermitDetails) {
        return accessControl.updateRolePermit(id, rolePermitDetails)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRolePermit(@PathVariable Long id) {
        return accessControl.deleteRolePermit(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /** 404 when the role has no permissions. */
    @GetMapping("/role/{roleId}")
    public ResponseEntity<List<RolePermit>> getRolePermitsByRoleId(@PathVariable Long roleId) {
        List<RolePermit> rolePermits = accessControl.findRolePermitsByRole(roleId);
        return rolePermits.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(rolePermits);
    }
}
