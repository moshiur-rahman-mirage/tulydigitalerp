package com.moshiur.tulydigital.identity.access;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final AccessControlService accessControl;

    public RoleController(AccessControlService accessControl) {
        this.accessControl = accessControl;
    }

    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(accessControl.getAllRoles());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Role> getRoleByName(@PathVariable String name) {
        return accessControl.findRoleByName(name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** 409 Conflict when a role with the same name exists. */
    @PostMapping
    public ResponseEntity<Role> addRole(@RequestBody Role role) {
        return accessControl.addRole(role)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody Role roleDetails) {
        return accessControl.renameRole(id, roleDetails)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<?> deleteRole(@PathVariable String name) {
        return accessControl.deleteRole(name) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
