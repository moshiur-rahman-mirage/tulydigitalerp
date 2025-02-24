package com.moshiur.tulydigital.jwt;

import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.XusersService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    private final XusersService service;
    private final EmpService empService;
    private final BusinessService businessService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenUtil jwtTokenUtil,
            UserDetailsService userDetailsService,
            XusersService service,
            EmpService empService,
            BusinessService businessService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
        this.service = service;
        this.empService = empService;
        this.businessService = businessService;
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

        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        Xusers user = service.findByZemail(username);
        Employee employee = empService.findByZidAndXstaff(user.getZid(), user.getXstaff());
        Business business = businessService.findByZid(user.getZid());


        List<String> roles = user.getXrole() != null ? List.of(user.getXrole()) : List.of("GUEST");
        String token = jwtTokenUtil.generateTokenWithRoles(username, roles);

        // Prepare the response
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("zid", user.getZid());
        response.put("zemail", user.getZemail());
        response.put("xwh", user.getXwh());
        response.put("xname", employee != null ? employee.getXname() : user.getZemail());
        response.put("xstaff", employee != null ? employee.getXstaff() : "");
        response.put("xroles", roles);
        response.put("zorg", business.getXname());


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
            Xusers user = service.findByZemail(username);

            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token validation failed");
        }
    }
}
