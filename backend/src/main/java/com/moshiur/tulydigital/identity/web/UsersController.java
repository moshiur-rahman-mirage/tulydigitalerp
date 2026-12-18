package com.moshiur.tulydigital.identity.web;

import com.moshiur.tulydigital.identity.domain.User;
import com.moshiur.tulydigital.identity.domain.UsersId;
import com.moshiur.tulydigital.identity.dto.XusersDTO;
import com.moshiur.tulydigital.identity.service.UsersService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.BaseController;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * User accounts. Validation errors are returned as plain text because the user screen shows
 * {@code error.response.data} directly.
 */
@RestController
@RequestMapping("/api/users")
public class UsersController extends BaseController<User, UsersId> {

    private final UsersService service;

    public UsersController(UsersService service) {
        this.service = service;
    }

    @Override
    protected CommonService<User, UsersId> getService() {
        return service;
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<String> handleBusinessRule(BusinessRuleException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @PostMapping
    public ResponseEntity<User> upsertUser(@RequestBody User user) {
        return ResponseEntity.ok(service.upsertUser(user));
    }

    @PatchMapping("/{zid}/{zemail}")
    public ResponseEntity<User> updateXusers(@PathVariable int zid, @PathVariable String zemail, @RequestBody User updatedUser) {
        return service.updateUser(zid, zemail, updatedUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/change-password")
    public ResponseEntity<User> changePass(@RequestBody XusersDTO request) {
        return service.changePassword(request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{zid}/{zemail}")
    public ResponseEntity<Void> deleteXusers(@PathVariable int zid, @PathVariable String zemail) {
        return service.deleteUser(zid, zemail) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User credentials) {
        return service.legacyLogin(credentials.getZemail(), credentials.getXpassword())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(401).body(Map.of("message", "Invalid credentials.")));
    }

    @GetMapping("/filteredUser/{zid}")
    public Page<XusersDTO> getFilteredItem(
            @PathVariable int zid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "zemail") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {
        return service.getAllUsers(zid, page, size, sortBy, ascending);
    }

    @GetMapping
    public Iterable<User> getItemsByZid(@RequestParam int zid) {
        return service.findByZid(zid);
    }
}
