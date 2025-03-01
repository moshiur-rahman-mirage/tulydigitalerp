package com.moshiur.tulydigital.license;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class LicenseValidator {
    private static final String PUBLIC_KEY = "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0NCk1JSUJJakFOQmdrcWhraUc5dzBCQVFFRkFBT0NBUThBTUlJQkNnS0NBUUVBa3dYTHJSMkQvREl0VmpPZTZYZ1gNCjNyMTRQNExvaDFaSjVWMjZpWlMya2lJQ0E2bjhHbkxLUFMxZ2tWTnVORHVaUVYyY2lVR2JnODZXY3hEcFo1dW4NCitvTWh2emtTOHU5QXYzNTlvejIvQWNYeVM0WTRWWEk5QytiR05aK2JTVU55emJWaUFmMytQbUMzU2tWeEM0ZWUNCk0vajBYYnhmNEJoUnJmT1J5NmtwNGNIMTd3UVpHNy9KcktNeXdKejczZ1IrL21CbEtxdGdiSzVxK1FTVE9VcHENCmpkRU9QOThaWjdBdW9IYmZrVHVJUVoxQmJGQ1NLNzVjM1kwczBBTmJrUjZVU0FSYzAzVFN2VjZOS1o5dDJPT0MNCnJUL25wV0llQmltZFZiTVhqYXd1TC9meEREdUM4c3ZWVjJsemJ3QTVtNUYyeHFsdHRMWmxodC9Ib3BjbEhzWnANCjJ3SURBUUFCDQotLS0tLUVORCBQVUJMSUMgS0VZLS0tLS0NCg==";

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

            System.out.println("License validation successful!");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}