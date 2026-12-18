package com.moshiur.tulydigital.identity.access;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-permissions")
public class UserPermitController {

    private final AccessControlService accessControl;

    public UserPermitController(AccessControlService accessControl) {
        this.accessControl = accessControl;
    }

    @PostMapping
    public ResponseEntity<String> assignOrUpdateUserPermission(
            @RequestParam String zemail,
            @RequestParam String resourceName,
            @RequestBody UserPermissionRequest request) {
        accessControl.assignUserPermission(zemail, resourceName, request);
        return ResponseEntity.ok("User permissions updated successfully.");
    }

    @DeleteMapping
    public ResponseEntity<String> revokeUserPermission(@RequestParam String zemail, @RequestParam String resourceName) {
        accessControl.revokeUserPermission(zemail, resourceName);
        return ResponseEntity.ok("User permissions revoked.");
    }
}
