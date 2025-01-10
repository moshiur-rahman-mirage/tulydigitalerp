package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.XusersDTO;
import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.XusersService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/xusers")
public class XusersController extends BaseController<Xusers,XusersId>{

    private final XusersService service;



    public XusersController(XusersService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createXusers(@RequestBody Xusers xusers) {

        System.out.println(xusers.getXwh());
        if (xusers.getXstaff() == null || xusers.getXstaff().isBlank()) {
            return ResponseEntity.badRequest().body("Validation failed: User ID cannot be blank.");
        }else if (xusers.getXpassword() == null || xusers.getXpassword().isBlank()) {
            return ResponseEntity.badRequest().body("Validation failed: Password cannot be blank.");
        } else if (xusers.getXpassword().length() < 4) {
            return ResponseEntity.badRequest().body("Validation failed: Password must be at least 4 characters long.");
        }

//        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        String encodedPassword = passwordEncoder.encode(xusers.getXpassword());
//        xusers.setXpassword(encodedPassword);

        if (!isBcryptEncoded(xusers.getXpassword())) {
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String encodedPassword = passwordEncoder.encode(xusers.getXpassword());
            xusers.setXpassword(encodedPassword);
        }


        Xusers savedUser = service.save(xusers);
        return ResponseEntity.ok(savedUser);
    }

    private boolean isBcryptEncoded(String password) {
        return password != null && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }

    @PutMapping("/{zid}/{zemail}")
    public ResponseEntity<?> updateXcodes(
            @PathVariable int zid,
            @PathVariable String zemail,
            @RequestBody Xusers updatedXusers) {

        if (updatedXusers.getXstaff() == null || updatedXusers.getXstaff().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Validation failed: 'User Position' field is required.");
        }

        XusersId id = new XusersId(zid, zemail);
        return service.findById(id)
                .map(existingXusers -> {
                    updatedXusers.setZid(existingXusers.getZid());
                    updatedXusers.setZemail(existingXusers.getZemail());
                    // Update the entity
                    return ResponseEntity.ok(service.save(updatedXusers));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{zid}/{zemail}")
    public ResponseEntity<Void> deleteXusers(
            @PathVariable int zid,
            @PathVariable String zemail) {
        XusersId id = new XusersId(zid, zemail);

        if (service.findById(id).isPresent()) {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }




    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Xusers xusers) {
        String zemail = xusers.getZemail();
        String xpassword = xusers.getXpassword();
        boolean isValid = service.validateUser(zemail, xpassword);

        if (isValid) {
            Xusers user = service.findByZemail(zemail);
            int zid = user.getZid();
            System.out.println(zid);
            String xwh = user.getXwh();
            String xrole = user.getXrole();

            // Create a response map to include zid, xwh, and a success message
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful!");
            response.put("zid", zid);
            response.put("xwh", xwh);
            response.put("xroles",xrole);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid credentials.");
            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    @GetMapping("/filteredUser/{zid}")
    public Page<XusersDTO> getFilteredItem(
            @PathVariable int zid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "zemail") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {





        return service.getAllUsers(zid,page, size, sortBy, ascending);
    }


    @Override
    protected CommonService<Xusers, XusersId> getService() {
        return service;
    }

    @GetMapping()
    public Iterable<Xusers> getItemsByZid(@RequestParam int zid) {
        return service.findByZid(zid);
    }




}


