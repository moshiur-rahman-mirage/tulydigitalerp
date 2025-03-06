package com.moshiur.tulydigital.license;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class LicenseManager {

    @Value("${license.key.file}")
    private String licenseFilePath;
    @Value("${license.generated.file}")
    private String generatedLicensePath;

    private static final String LICENSE_KEY_FILENAME = "LicenseKey.txt";

    public  void checkLicense(String profile,int validity) throws Exception {
        System.out.println("----------------------------------------------------------");
        System.out.println("Active Profile: " + profile);

        Path licenseKeyPath = Paths.get(licenseFilePath);
        Path licensePath = Paths.get(generatedLicensePath);

        if ("prod".equalsIgnoreCase(profile)) {
            handleProductionLicense(licenseKeyPath,licensePath,validity);
        } else if ("dev".equalsIgnoreCase(profile)) {
            handleDevelopmentLicense(licenseKeyPath,licensePath, validity);
        } else {
            System.out.println("Unknown profile: " + profile + ". Exiting.");
            System.exit(1);
        }
    }

    private void handleProductionLicense(Path licenseKeyPath,Path licensePath,int validity) throws Exception {
//         if license path have license file
        if (Files.exists(licensePath)) {
            String license = new String(Files.readAllBytes(licensePath), StandardCharsets.UTF_8).trim();
            if (!LicenseValidator.validate(license)) {
                throw new Exception("Invalid license");
            }
            System.out.println("Production mode: License validated successfully.");
        } else {
//            license path doesn't have license file. so generate a key from hardware info.
            InputStream licenseKeyStream = getClass().getClassLoader().getResourceAsStream(LICENSE_KEY_FILENAME);
            if (licenseKeyStream == null) {
                generateHardwareKeyFile();
            } else {
                System.out.println("Production mode: LicenseKey.txt found in classpath.");
                System.out.println("Please provide a valid 'license.key' file corresponding to this LicenseKey.");
            }
            System.exit(0);
        }
    }

    private void handleDevelopmentLicense(Path licenseKeyPath,Path licensePath, int validity) throws Exception {
        System.out.println("License Path: " + licenseKeyPath);

        if (Files.exists(licenseKeyPath)) {
            System.out.println("License key file found at: " + licenseKeyPath);
            String baseKey = Files.readString(licenseKeyPath, StandardCharsets.UTF_8).trim();
            System.out.println("License Key Read: " + baseKey);
            String license = LicenseGenerator.generateLicense(baseKey, validity);
            Files.write(licensePath, license.getBytes(StandardCharsets.UTF_8));

            System.out.println("License generated and saved to " + licensePath.toAbsolutePath());
        } else {
            System.out.println("Dev mode: License file not needed");
        }
    }

    private void generateHardwareKeyFile() throws Exception {
        String hardwareKey = HardwareFingerprint.generate();
        File outputFile = new File(LICENSE_KEY_FILENAME);
        try (FileWriter writer = new FileWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write(hardwareKey);
        }
        System.out.println("Production mode: 'license.key' not found.");
        System.out.println("Generated LicenseKey.txt from hardware fingerprint. Please send this file to the licensing team.");
    }
}
