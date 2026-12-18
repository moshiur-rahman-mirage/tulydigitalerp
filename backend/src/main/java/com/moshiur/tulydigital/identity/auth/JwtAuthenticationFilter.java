package com.moshiur.tulydigital.identity.auth;

import com.moshiur.tulydigital.shared.security.TenantPrincipal;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authenticates requests that carry a valid bearer token. The principal is a {@link TenantPrincipal}
 * holding the username and the business ID ({@code zid}) from the token's claims.
 *
 * <p>A token that is invalid, expired or has no {@code zid} claim (issued before business IDs were
 * added to tokens) leaves the request unauthenticated, so the user has to log in again.
 */
@Configuration
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil) {
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            jwtTokenUtil.verifiedClaims(authHeader.substring(7)).ifPresent(claims -> authenticate(claims, request));
        }
        chain.doFilter(request, response);
    }

    private static void authenticate(Claims claims, HttpServletRequest request) {
        if (claims.getSubject() == null || !(claims.get(JwtTokenUtil.ZID_CLAIM) instanceof Number zid)) {
            return;
        }
        Object roles = claims.get("roles");
        String role = roles instanceof Number number ? String.valueOf(number.longValue()) : "0";

        TenantPrincipal principal = new TenantPrincipal(claims.getSubject(), zid.intValue());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
