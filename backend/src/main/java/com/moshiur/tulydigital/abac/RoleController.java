package com.moshiur.tulydigital.abac;

import com.moshiur.tulydigital.abac.Role;
import com.moshiur.tulydigital.abac.RoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    // Get all roles
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }

    // Get a role by name
    @GetMapping("/name/{name}")
    public ResponseEntity<Role> getRoleByName(@PathVariable String name) {
        return roleRepository.findByName(name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add a new role
    @PostMapping
    public ResponseEntity<Role> addRole(@RequestBody Role role) {
        if (roleRepository.findByName(role.getName()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409 Conflict if role already exists
        }
        Role savedRole = roleRepository.save(role);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRole);
    }

    // Update an existing role
    @PutMapping("/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody Role roleDetails) {
        return roleRepository.findById(id).map(existingRole -> {
            existingRole.setName(roleDetails.getName()); // Update fields as needed
            Role updatedRole = roleRepository.save(existingRole);
            return ResponseEntity.ok(updatedRole);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{name}")
    @Transactional
    public ResponseEntity<?> deleteRole(@PathVariable String name) {
        return roleRepository.findByName(name).map(role -> {
            roleRepository.delete(role);
            return ResponseEntity.ok().build(); // Explicit confirmation
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
