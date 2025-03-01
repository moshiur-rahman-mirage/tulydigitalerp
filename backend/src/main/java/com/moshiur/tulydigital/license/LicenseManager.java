package com.moshiur.tulydigital.license;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LicenseManager {
    private static final Path LICENSE_PATH = Paths.get("license.key");

    public static void checkLicense() throws Exception {
        if(!Files.exists(LICENSE_PATH)) {
            try {
                // Generate hardware fingerprint key
                String hardwareKey = HardwareFingerprint.generate();

                File outputFile = new File("LicenseKey.txt");
                try (FileWriter writer = new FileWriter(outputFile, StandardCharsets.UTF_8)) {
                    writer.write(hardwareKey);
                }
                System.out.println("License file not found. License key generated and written to 'LicenseKey.txt'.");
                System.out.println("Please send this file to the licensing team.");

            } catch (Exception e) {
                System.err.println("Error generating hardware key: " + e.getMessage());
                e.printStackTrace();
            }
            System.exit(0);

        }else {
            String license = new String(Files.readAllBytes(LICENSE_PATH));
            if(!LicenseValidator.validate(license)) {
                throw new Exception("Invalid license");
            }
        }

    }
}
