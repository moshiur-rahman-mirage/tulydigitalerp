package com.moshiur.tulydigital.jwt;

import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.model.User;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.UsersService;
import com.moshiur.tulydigital.service.BusinessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UsersService service;
    private final EmpService empService;
    private final BusinessService businessService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenUtil jwtTokenUtil,
            UserDetailsService userDetailsService,
            UsersService service,
            EmpService empService,
            BusinessService businessService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.service = service;
        this.empService = empService;
        this.businessService = businessService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String email = request.get("zemail");
        String password = request.get("xpassword");

        // Hardcoded superadmin
        if ("admin".equals(email) && "@Moshiur@".equals(password)) {
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwtTokenUtil.generateTokenWithRoles("su", 0L)); // role 0 for superadmin
            response.put("zid", 10000);
            response.put("zemail", "su");
            response.put("xwh", "superwh");
            response.put("xname", "Super Admin");
            response.put("xstaff", "SA");
            response.put("xroles", 0);
            response.put("zorg", "SuperOrg");

            System.out.println("Superadmin logged in!");
            return ResponseEntity.ok(response);
        }

        // Normal DB-based authentication
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        User user = service.findByZemail(username);
        Employee employee = empService.findByZidAndXstaff(user.getZid(), user.getXstaff());
        Business business = businessService.findByZid(user.getZid());

// Safe role handling: default to 0 if null
        Long roles = user.getRoleid() != null ? user.getRoleid() : 0L;

        String token = jwtTokenUtil.generateTokenWithRoles(username, roles);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("zid", user.getZid());
        response.put("zemail", user.getZemail());
        response.put("xwh", user.getXwh());
        response.put("xname", employee != null ? employee.getXname() : user.getZemail());
        response.put("xstaff", employee != null ? employee.getXstaff() : "");
        response.put("xroles", roles);
        response.put("zorg", business != null ? business.getXname() : ""); // also handle null business

        return ResponseEntity.ok(response);
    }


    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            if (!jwtTokenUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            String username = jwtTokenUtil.extractUsername(token);
            User user = service.findByZemail(username);

            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token validation failed");
        }
    }
}
