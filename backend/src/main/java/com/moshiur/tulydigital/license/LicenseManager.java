package com.moshiur.tulydigital.license;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LicenseManager {
    private static final Path LICENSE_PATH = Paths.get("license.key");

    public static void checkLicense() throws Exception {
        if(!Files.exists(LICENSE_PATH)) {
            throw new Exception("License file missing");
        }

        String license = new String(Files.readAllBytes(LICENSE_PATH));
        if(!LicenseValidator.validate(license)) {
            throw new Exception("Invalid license");
        }
    }
}
