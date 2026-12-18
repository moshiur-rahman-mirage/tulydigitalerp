package com.moshiur.tulydigital.identity.auth;

import com.moshiur.tulydigital.identity.domain.User;
import com.moshiur.tulydigital.identity.service.UsersService;
import com.moshiur.tulydigital.masterdata.MasterDataLookup;
import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.domain.Employee;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Logs users in and checks tokens.
 *
 * <p>Deliberately not in a {@code service} package: the audit aspect records calls to those, and
 * login arguments contain the password.
 */
@Service
public class LoginService {

    private static final Logger log = LoggerFactory.getLogger(LoginService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UsersService usersService;
    private final MasterDataLookup masterData;

    public LoginService(AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil,
                        UsersService usersService, MasterDataLookup masterData) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.usersService = usersService;
        this.masterData = masterData;
    }

    /**
     * Authenticates the user and returns the JWT with the user's business, store, name and role.
     * Wrong credentials throw {@code BadCredentialsException} (HTTP 401).
     */
    public Map<String, Object> login(String email, String password) {
        // Built-in superadmin account (see AuthController's history); kept as-is.
        if ("admin".equals(email) && "@Moshiur@".equals(password)) {
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwtTokenUtil.generateToken("su", 0L, 10000)); // role 0 for superadmin
            response.put("zid", 10000);
            response.put("zemail", "su");
            response.put("xwh", "superwh");
            response.put("xname", "Super Admin");
            response.put("xstaff", "SA");
            response.put("xroles", 0);
            response.put("zorg", "SuperOrg");
            log.warn("Built-in superadmin account logged in");
            return response;
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        User user = usersService.findByZemail(username);
        Employee employee = masterData.findEmployee(user.getZid(), user.getXstaff());
        Business business = masterData.findBusiness(user.getZid());

        Long roles = user.getRoleid() != null ? user.getRoleid() : 0L;

        Map<String, Object> response = new HashMap<>();
        response.put("token", jwtTokenUtil.generateToken(username, roles, user.getZid()));
        response.put("zid", user.getZid());
        response.put("zemail", user.getZemail());
        response.put("xwh", user.getXwh());
        response.put("xname", employee != null ? employee.getXname() : user.getZemail());
        response.put("xstaff", employee != null ? employee.getXstaff() : "");
        response.put("xroles", roles);
        response.put("zorg", business != null ? business.getXname() : "");
        return response;
    }

    /** The user a bearer token belongs to, or empty when the token is invalid or has no business ID. */
    public Optional<User> userForToken(String authorizationHeader) {
        String token = authorizationHeader.startsWith("Bearer ") ? authorizationHeader.substring(7) : authorizationHeader;
        return jwtTokenUtil.verifiedClaims(token)
                .filter(claims -> claims.get(JwtTokenUtil.ZID_CLAIM) instanceof Number)
                .map(claims -> usersService.findByZemail(claims.getSubject()));
    }
}
