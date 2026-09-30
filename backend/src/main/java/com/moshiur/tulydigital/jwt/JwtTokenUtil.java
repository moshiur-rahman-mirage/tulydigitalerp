package com.moshiur.tulydigital.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtTokenUtil {

    private final boolean securityEnabled;
    private final SecretKey key;
    private final Duration tokenLifetime;

    public JwtTokenUtil(
            @Value("${security.enabled:true}") boolean securityEnabled,
            @Value("${security.jwt.secret:}") String base64Key,
            @Value("${security.jwt.expiration:PT10H}") Duration tokenLifetime) {
        this.securityEnabled = securityEnabled;
        this.key = decodeSigningKey(base64Key, securityEnabled);
        this.tokenLifetime = tokenLifetime;
    }

    private static SecretKey decodeSigningKey(String base64Key, boolean securityEnabled) {
        if (base64Key == null || base64Key.isBlank()) {
            if (securityEnabled) {
                throw new IllegalStateException("JWT_SECRET must be configured when security is enabled");
            }
            return null;
        }
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            if (keyBytes.length < 32) {
                throw new IllegalArgumentException("JWT_SECRET must contain at least 32 random bytes");
            }
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("JWT_SECRET must be Base64-encoded random key material", e);
        }
    }

    private SecretKey signingKey() {
        if (key == null) {
            throw new IllegalStateException("JWT_SECRET must be configured to issue tokens");
        }
        return key;
    }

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
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(tokenLifetime)))
                .signWith(signingKey())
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
                    .verifyWith(signingKey())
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
            return Jwts.claims().build();
        }
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
