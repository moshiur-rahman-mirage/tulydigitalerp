package com.moshiur.tulydigital.jwt;

import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.model.Zbusiness;
import com.moshiur.tulydigital.service.ZbusinessService;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.XusersService;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;

    @Autowired
    private final XusersService service;

    @Autowired
    private final EmpService empService;

    @Autowired
    private final ZbusinessService zbusinessService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenUtil jwtTokenUtil,
            UserDetailsService userDetailsService,
            XusersService service,
            EmpService empService,
            ZbusinessService zbusinessService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
        this.service = service;
        this.empService = empService;
        this.zbusinessService = zbusinessService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.get("zemail"),
                        request.get("xpassword")
                )
        );

        // Get the authenticated user's username (email in this case)
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();

        // Fetch the user details from the database
        Xusers user = service.findByZemail(username);
        Employee employee = empService.findByZidAndXstaff(user.getZid(), user.getXstaff());
        Zbusiness zbusiness = zbusinessService.findByZid(user.getZid());

        // Load UserDetails for token generation
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // Generate the JWT token
        String token = jwtTokenUtil.generateToken(userDetails);

        // Prepare the response with additional fields
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("zid", user.getZid());
        response.put("xwh", user.getXwh());
        response.put("xname", employee != null ? employee.getXname() : user.getZemail());
        response.put("xroles", user.getXrole());
        response.put("zorg", zbusiness.getZorg());

        System.out.println(response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        try {
            // Extract token from "Bearer <token>" format
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            if (!jwtTokenUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            // Get username from token
            String username = jwtTokenUtil.extractUsername(token);

            // Fetch user details (optional)
            Xusers user = service.findByZemail(username);

            // Respond with user details
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token validation failed");
        }
    }
}