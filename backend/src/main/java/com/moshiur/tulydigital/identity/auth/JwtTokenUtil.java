package com.moshiur.tulydigital.identity.auth;

import java.util.Optional;

import com.moshiur.tulydigital.identity.config.SecurityProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Component
public class JwtTokenUtil {

    private final boolean securityEnabled;
    private final SecretKey key;
    private final Duration tokenLifetime;

    public JwtTokenUtil(SecurityProperties securityProperties) {
        this.securityEnabled = securityProperties.isEnabled();
        this.key = decodeSigningKey(securityProperties.getJwt().getSecret(), securityEnabled);
        this.tokenLifetime = securityProperties.getJwt().getExpiration();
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


    /** Claim holding the user's business ID; the server's only source of {@code zid}. */
    public static final String ZID_CLAIM = "zid";

    /** Issues a token for the user, their role and their business. */
    public String generateToken(String username, Long roles, int zid) {
        Map<String, Object> claims = Map.of("roles", roles, ZID_CLAIM, zid);
        return createToken(claims, username);
    }

    /**
     * The verified claims of a token, or empty when it is malformed, expired or wrongly signed.
     * Tokens are verified whenever a signing key is configured, also when security enforcement is off,
     * because the business ID is read from them.
     */
    public Optional<Claims> verifiedClaims(String token) {
        if (key == null || token == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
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





}
