package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.XusersDTO;
import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.User;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.XusersService;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class XusersController extends BaseController<User, XusersId> {

    private final XusersService service;

    @Autowired
    private ChangeLogService changeLogService;

    public XusersController(XusersService service) {
        this.service = service;
    }

    /**
     * Creates a new user.
     *
     * @param user The request body containing user details.
     * @return ResponseEntity with the created user or an error message.
     */
    @PostMapping
    public ResponseEntity<?> createXusers(@RequestBody User user) {
        // Validate the user input
        if (user.getXstaff() == null || user.getXstaff().isBlank()) {
            return ResponseEntity.badRequest().body("Validation failed: User ID cannot be blank.");
        } else if (user.getXpassword() == null || user.getXpassword().isBlank()) {
            return ResponseEntity.badRequest().body("Validation failed: Password cannot be blank.");
        } else if (user.getXpassword().length() < 4) {
            return ResponseEntity.badRequest().body("Validation failed: Password must be at least 4 characters long.");
        }

        // Encode the password if it is not already encoded
        if (!isBcryptEncoded(user.getXpassword())) {
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String encodedPassword = passwordEncoder.encode(user.getXpassword());
            user.setXpassword(encodedPassword);
        }

        // Save the user
        User savedUser = service.save(user);

        // Log the creation of the user
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "xusers",
                savedUser.getZemail(),
                null, // No row for header
                null, // Old data is null for POST
                savedUser
        );

        return ResponseEntity.ok(savedUser);
    }

    /**
     * Checks if a password is already BCrypt encoded.
     *
     * @param password The password to check.
     * @return True if the password is BCrypt encoded, otherwise false.
     */
    private boolean isBcryptEncoded(String password) {
        return password != null && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }

    /**
     * Updates an existing user.
     *
     * @param zid           The zone ID.
     * @param zemail        The user email.
     * @param updatedUser The request body containing updated user details.
     * @return ResponseEntity with the updated user or an error message.
     */
    @PatchMapping("/{zid}/{zemail}")
    public ResponseEntity<?> updateXusers(
            @PathVariable int zid,
            @PathVariable String zemail,
            @RequestBody User updatedUser) {

        // Validate the user input
        if (updatedUser.getXstaff() == null || updatedUser.getXstaff().isBlank()) {
            return ResponseEntity.badRequest().body("Validation failed: 'User Position' field is required.");
        }

        XusersId id = new XusersId(zid, zemail);
        return service.findById(id)
                .map(existingXusers -> {
                    // Log the old data before updating
                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "xusers",
                            zemail,
                            null, // No row for header
                            existingXusers, // Old data
                            updatedUser // New data
                    );

                    // Update the user
                    updatedUser.setZid(existingXusers.getZid());
                    updatedUser.setZemail(existingXusers.getZemail());
                    User savedUser = service.save(updatedUser);

                    return ResponseEntity.ok(savedUser);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/change-password")
    public ResponseEntity<?> changePass(@RequestBody XusersDTO updatedXusers) {
        if (updatedXusers.getXpasswordold() == null || updatedXusers.getXpasswordold().isBlank()) {
            return ResponseEntity.badRequest().body("Old password is required.");
        }
        if (updatedXusers.getXpasswordnew() == null || updatedXusers.getXpasswordnew().isBlank()) {
            return ResponseEntity.badRequest().body("New password is required.");
        }
        if (updatedXusers.getXpasswordconfirm() == null || updatedXusers.getXpasswordconfirm().isBlank()) {
            return ResponseEntity.badRequest().body("Password confirmation is required.");
        }
        if (!updatedXusers.getXpasswordnew().equals(updatedXusers.getXpasswordconfirm())) {
            return ResponseEntity.badRequest().body("New password and confirmation do not match.");
        }

        XusersId id = new XusersId(updatedXusers.getZid(), updatedXusers.getZemail());

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return service.findById(id)
                .map(existingXusers -> {
                    if (!passwordEncoder.matches(updatedXusers.getXpasswordold(), existingXusers.getXpassword())) {
                        return ResponseEntity.badRequest().body("Wrong Old Password.");
                    }
                    String encodedNewPassword = passwordEncoder.encode(updatedXusers.getXpasswordnew());
                    existingXusers.setXpassword(encodedNewPassword);

                    User savedUser = service.save(existingXusers);

                    return ResponseEntity.ok(savedUser);
                })
                .orElse(ResponseEntity.notFound().build());
    }





    /**
     * Deletes an existing user.
     *
     * @param zid    The zone ID.
     * @param zemail The user email.
     * @return ResponseEntity with no content or a not found error.
     */
    @DeleteMapping("/{zid}/{zemail}")
    public ResponseEntity<Void> deleteXusers(
            @PathVariable int zid,
            @PathVariable String zemail) {
        XusersId id = new XusersId(zid, zemail);

        return service.findById(id)
                .map(existingXusers -> {
                    // Log the deletion of the user
                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "xusers",
                            zemail,
                            null, // No row for header
                            existingXusers, // Old data
                            null // New data is null for DELETE
                    );

                    // Delete the user
                    service.deleteById(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Authenticates a user.
     *
     * @param users The request body containing user credentials.
     * @return ResponseEntity with login details or an error message.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User users) {
        String zemail = users.getZemail();
        String xpassword = users.getXpassword();
        boolean isValid = service.validateUser(zemail, xpassword);

        if (isValid) {
            User user = service.findByZemail(zemail);
            int zid = user.getZid();
            String xwh = user.getXwh();
            Long xrole = user.getRoleid();

            // Create a response map with login details
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful!");
            response.put("zid", zid);
            response.put("xwh", xwh);
            response.put("xroles", xrole);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid credentials.");
            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    /**
     * Retrieves a paginated list of filtered users.
     *
     * @param zid       The zone ID.
     * @param page      The page number (default: 0).
     * @param size      The page size (default: 10).
     * @param sortBy    The field to sort by (default: "zemail").
     * @param ascending Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered users.
     */
    @GetMapping("/filteredUser/{zid}")
    public Page<XusersDTO> getFilteredItem(
            @PathVariable int zid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "zemail") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        return service.getAllUsers(zid, page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<User, XusersId> getService() {
        return service;
    }

    /**
     * Retrieves all users for a specific zone ID.
     *
     * @param zid The zone ID.
     * @return An iterable list of users.
     */
    @GetMapping
    public Iterable<User> getItemsByZid(@RequestParam int zid) {
        return service.findByZid(zid);
    }
}