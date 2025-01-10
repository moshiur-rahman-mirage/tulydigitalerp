package com.moshiur.tulydigital.jwt;

import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.model.Zbusiness;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.XusersService;
import com.moshiur.tulydigital.service.ZbusinessService;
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
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    private final XusersService service;
    private final EmpService empService;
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

        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        Xusers user = service.findByZemail(username);
        Employee employee = empService.findByZidAndXstaff(user.getZid(), user.getXstaff());
        Zbusiness zbusiness = zbusinessService.findByZid(user.getZid());

        // Generate JWT token with roles
//        List<String> roles = List.of(user.getXrole());
        List<String> roles = user.getXrole() != null ? List.of(user.getXrole()) : List.of("GUEST");
        System.out.println(roles+"rols is ");
        String token = jwtTokenUtil.generateTokenWithRoles(username, roles);

        // Prepare the response
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("zid", user.getZid());
        response.put("xwh", user.getXwh());
        response.put("xname", employee != null ? employee.getXname() : user.getZemail());
        response.put("xroles", roles);
        response.put("zorg", zbusiness.getZorg());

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
