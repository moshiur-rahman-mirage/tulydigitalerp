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

    private static final String PRIVATE_KEY = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQD0R3to/heot8D2SX71EqAfkKPx3ee2AaJDMSiIFq9J3KLzmItPm8hEXGV0XvIMvYy/Zkd5mB1T9O4uMA8KHtghV5EOZxxMu3u3fUqVh/V3xpOhIsxFmB01biHYhmHQQdjvWPQkz9Z2RdBeFU1aOtSy29q0L9b5UJKsrVUDQivBA+I1T6bxYVpWzq7ZHNx+8w4l03erNyrxy624AQSDCpAeDuTTYTDEoc9lJMWOuL6STEs5Gt8BDbyoUzqdcxTGTgWQ3tnmVw4tuXPebuP37ZcJmrRGS2lqHzb/DCcs7C9ov0hiurfpT8BdUpKkiV+loKQHj+cELiUT5/Kd1cGT7xl9AgMBAAECggEAJtvJJqxG5LSoajVKUB9wn9zRK5xGbBZJ8uDaxv0+0KPbux7gyF7qZm+BRxgEbqDnhxn01EOtpKmhivDjr5M1A+bLYSxnXNB1L3zrlKpeUrmgyeEAeDCostNsaGaGIEwdP4PZwJJcVg+ohBLk7W3O4I3nNkMm8h2OW5AuJhjMX4VYUaYF1G2FTDew3JS7gy6cNLx53NitjhVmEgW1ow13zZ0nlAcAtB5aEL61CfHq+QIjazLCNe70ye4m/99q3VfZCjqIROeTWO+/IZUPAmOcK+M8u4WolUDs4MOdhPY4ecKyhZ7+BKOGI5yaqwdq0ohdXjM+nLrEuqH60o2+4DByiQKBgQD8x8VNkrFPh74pI10l1UVXAzaQdjJ9zgT60MTtgcGIYWGLJ8blqkZZs2Td6l8UySfifD+2iYwGPPvba2t0Ec9byUF/WAY7RMyr2XzEF7LapwsC+yWR+qK4wRQDitbe08BpXM6S/C+QBTblbo4r9K9R2pLVkpt4l1Mov8CHa4lzFQKBgQD3Y/37lJESZZkJw6IC0xnkdOakRb7yTpJlvRvLjQ3at9jKdOWIX2zVplY3TBLF0vY4te1QKzU0IRLmWxuEqxKKeCHLmZWhCv5l/zUV+Z3+tDxrxqQ1hefPlaPCNMxOTg/gEKi6pt7jY6MgH1hKU6Hd+35fAoKYzsB/uHY5ZFxGyQKBgQCehX1DH4pYcK0dSVMh5bQ9VAOE5srVQDy5OfE1bNj8eO1eAgzmfDjwCeNok5EbDOcZTof6JhoM03Oyb5QMTxr12alcfcwyoPuljZeDtcTxAC6UqQEvobkoGdU+P3RueubAbHYTkVkWfV6m1QUNpb3InETW8MDVCDkbZd0MT7D73QKBgCAetnI8pt1JnaYb5WQSfpEf8HYxrAoP04gsFnjGNp9IMXiP1uFu6lWPBDCnyuQucNOKI2a+RWkgRjDscVU3VO/viwvBRCElqUQa74yL3UydoB6qKtXcLe3Q0vM7Ia+lCQChiRa65cOGQz6/cxorY5/LsGurisNGTM4IaCkpc6WpAoGBAMh5/jxTUAEqqu76lWCsPlcTFHhzMb5dTH5ECwilKCJsIiJRGN9UTm9++aCGUwKOW/i4X7BonnRWS0m+fPJx26rCltuZAMqqxqvxVM6Ckd0M8v+KZty7NyNRvH/qYFrKeI4tYlS6a+ZWPgfZ7EbQpe4ffrbto7hTHOMuE1ASr4nJ";

    public static String generateLicense(String fingerprint, int validDays) throws Exception {
        // Convert PEM to PrivateKey
        byte[] keyBytes = Base64.getDecoder().decode(PRIVATE_KEY);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        PrivateKey privateKey = KeyFactory.getInstance("RSA").generatePrivate(spec);

        return Jwts.builder()
                .claim("hw", fingerprint)
                .setExpiration(Date.from(Instant.now().plusSeconds(validDays * 86400L)))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
