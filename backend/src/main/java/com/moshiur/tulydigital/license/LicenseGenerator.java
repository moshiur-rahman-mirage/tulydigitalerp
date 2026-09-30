package com.moshiur.tulydigital.license;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

public class LicenseGenerator {

    public static String generateLicense(String fingerprint, int validDays, String base64PrivateKey)
            throws Exception {
        if (base64PrivateKey == null || base64PrivateKey.isBlank()) {
            throw new IllegalStateException("LICENSE_SIGNING_PRIVATE_KEY is required to generate licenses");
        }

        byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        PrivateKey privateKey = KeyFactory.getInstance("RSA").generatePrivate(spec);

        return Jwts.builder()
                .claim("hw", fingerprint)
                .setExpiration(Date.from(Instant.now().plusSeconds(validDays * 86400L)))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
