package com.moshiur.tulydigital.identity.access;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/user-permissions")
public class UserPermitController {

    @Autowired
    private UserPermitRepository userPermitRepository;

    @PostMapping
    public ResponseEntity<String> assignOrUpdateUserPermission(
            @RequestParam String zemail,
            @RequestParam String resourceName,
            @RequestBody UserPermissionRequest request
    ) {
        Optional<UserPermits> existingPermit = userPermitRepository.findByZemailAndResourceName(zemail, resourceName);
        UserPermits permit;

        if (existingPermit.isPresent()) {
            permit = existingPermit.get();
        } else {
            permit = new UserPermits();
            permit.setZemail(zemail);
            permit.setResourceName(resourceName);
        }

        permit.setCanAdd(request.isCanAdd());
        permit.setCanUpdate(request.isCanUpdate());
        permit.setCanDelete(request.isCanDelete());
        permit.setCanView(request.isCanView());
        permit.setCanViewReport(request.isCanViewReport());

        userPermitRepository.save(permit);
        return ResponseEntity.ok("User permissions updated successfully.");
    }

    @DeleteMapping
    public ResponseEntity<String> revokeUserPermission(
            @RequestParam String zemail,
            @RequestParam String resourceName
    ) {
        userPermitRepository.deleteByZemailAndResourceName(zemail, resourceName);
        return ResponseEntity.ok("User permissions revoked.");
    }
}

