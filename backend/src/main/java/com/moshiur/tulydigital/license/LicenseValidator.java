package com.moshiur.tulydigital.license;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.jsonwebtoken.*;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

public class LicenseValidator {

    private static final Logger log = LoggerFactory.getLogger(LicenseValidator.class);

    private static final String PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA9Ed7aP4XqLfA9kl+9RKgH5Cj8d3ntgGiQzEoiBavSdyi85iLT5vIRFxldF7yDL2Mv2ZHeZgdU/TuLjAPCh7YIVeRDmccTLt7t31KlYf1d8aToSLMRZgdNW4h2IZh0EHY71j0JM/WdkXQXhVNWjrUstvatC/W+VCSrK1VA0IrwQPiNU+m8WFaVs6u2RzcfvMOJdN3qzcq8cutuAEEgwqQHg7k02EwxKHPZSTFjri+kkxLORrfAQ28qFM6nXMUxk4FkN7Z5lcOLblz3m7j9+2XCZq0Rktpah82/wwnLOwvaL9IYrq36U/AXVKSpIlfpaCkB4/nBC4lE+fyndXBk+8ZfQIDAQAB";

    public static boolean validate(String license) {
        try {
            // 1. Convert Base64 string to PublicKey
            byte[] publicKeyBytes = Base64.getDecoder().decode(PUBLIC_KEY);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec);

            // 2. Parse and verify JWT
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(license);

            Claims claims = jws.getPayload();
            Date expiration = claims.getExpiration();
            if (expiration.before(new Date())) {
                
                return false;
            }

            // 3. Verify hardware fingerprint
            String licensedFingerprint = claims.get("hw", String.class);
            if (licensedFingerprint == null) {
                
                return false;
            }

            String currentFingerprint = HardwareFingerprint.generate();
            if (!currentFingerprint.equals(licensedFingerprint)) {
                
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.warn("License validation failed: {}", e.toString());
            return false;
        }
    }
}