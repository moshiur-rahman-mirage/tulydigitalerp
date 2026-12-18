package com.moshiur.tulydigital.identity.access;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role-permits")
public class RolePermitController {

    private final RolePermitRepository rolePermitRepository;

    public RolePermitController(RolePermitRepository rolePermitRepository) {
        this.rolePermitRepository = rolePermitRepository;
    }

    // Get all role permits
    @GetMapping
    public ResponseEntity<List<RolePermit>> getAllRolePermits() {
        return ResponseEntity.ok(rolePermitRepository.findAll());
    }

    // Get a role permit by ID
    @GetMapping("/{id}")
    public ResponseEntity<RolePermit> getRolePermitById(@PathVariable Long id) {
        return rolePermitRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add a new role permit
    @PostMapping
    public ResponseEntity<RolePermit> addRolePermit(@RequestBody RolePermit rolePermit) {
        RolePermit savedRolePermit = rolePermitRepository.save(rolePermit);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRolePermit);
    }

    // Update an existing role permit
    @PutMapping("/{id}")
    public ResponseEntity<RolePermit> updateRolePermit(@PathVariable Long id, @RequestBody RolePermit rolePermitDetails) {
        return rolePermitRepository.findById(id).map(existingRolePermit -> {
            existingRolePermit.setResourceName(rolePermitDetails.getResourceName());
            existingRolePermit.setRoleId(rolePermitDetails.getRoleId());
            existingRolePermit.setCanAdd(rolePermitDetails.isCanAdd());
            existingRolePermit.setCanUpdate(rolePermitDetails.isCanUpdate());
            existingRolePermit.setCanDelete(rolePermitDetails.isCanDelete());
            existingRolePermit.setCanView(rolePermitDetails.isCanView());
            existingRolePermit.setCanViewReport(rolePermitDetails.isCanViewReport());

            RolePermit updatedRolePermit = rolePermitRepository.save(existingRolePermit);
            return ResponseEntity.ok(updatedRolePermit);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Delete a role permit
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteRolePermit(@PathVariable Long id) {
        return rolePermitRepository.findById(id).map(rolePermit -> {
            rolePermitRepository.delete(rolePermit);
            return ResponseEntity.ok().build();
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get role permits by roleId
    @GetMapping("/role/{roleId}")
    public ResponseEntity<List<RolePermit>> getRolePermitsByRoleId(@PathVariable Long roleId) {
        List<RolePermit> rolePermits = rolePermitRepository.findByRoleId(roleId);
        if (rolePermits.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rolePermits);
    }

}

