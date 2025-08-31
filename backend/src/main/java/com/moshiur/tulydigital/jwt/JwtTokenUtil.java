package com.moshiur.tulydigital.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtTokenUtil{
    @Value("${security.enabled:true}")
    private boolean securityEnabled;

    String base64Key = "r8FzL9v7J2t5B0YhN3kVqW1cP6sD4xMzQ7uAeT9yR1g=";
    SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(base64Key));


    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }



    public String generateTokenWithRoles(String username, Long roles) {
        Map<String, Object> claims = Map.of("roles", roles);
        return createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        // 10 hours
        long expirationTime = 1000 * 60 * 60 * 10;
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return securityEnabled ? extractClaim(token, Claims::getSubject) : "Anonymous";
    }

    public Long extractRoles(String token) {
        if (!securityEnabled) {
            return 0L;
        }
        Claims claims = extractAllClaims(token);
        return claims.get("roles", Long.class);
    }

    public boolean validateToken(String token) {
        if (!securityEnabled) {
            return true;
        }
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        if (!securityEnabled) {
            // Create empty claims using builder
            return Jwts.claims().build();
        }
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}