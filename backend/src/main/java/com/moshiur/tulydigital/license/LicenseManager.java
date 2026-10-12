package com.moshiur.tulydigital.license;

import com.moshiur.tulydigital.config.properties.LicenseProperties;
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

    private final LicenseProperties licenseProperties;

    public LicenseManager(LicenseProperties licenseProperties) {
        this.licenseProperties = licenseProperties;
    }

    private static final String LICENSE_KEY_FILENAME = "LicenseKey.txt";

    public  void checkLicense(String profile,int validity) throws Exception {
        
        

        Path licenseKeyPath = Paths.get(licenseProperties.getKey().getFile());
        Path licensePath = Paths.get(licenseProperties.getGenerated().getFile());

        if ("prod".equalsIgnoreCase(profile)) {
            handleProductionLicense(licenseKeyPath,licensePath,validity);
        } else if ("dev".equalsIgnoreCase(profile) || "test".equalsIgnoreCase(profile)) {
            handleDevelopmentLicense(licenseKeyPath,licensePath, validity);
        } else {
            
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
            
        } else {
//            license path doesn't have license file. so generate a key from hardware info.
            InputStream licenseKeyStream = getClass().getClassLoader().getResourceAsStream(LICENSE_KEY_FILENAME);
            if (licenseKeyStream == null) {
                generateHardwareKeyFile();
            } else {
                
                
            }
            System.exit(0);
        }
    }

    private void handleDevelopmentLicense(Path licenseKeyPath,Path licensePath, int validity) throws Exception {
        

        if (Files.exists(licenseKeyPath)) {
            
            String baseKey = Files.readString(licenseKeyPath, StandardCharsets.UTF_8).trim();
            
                String license = LicenseGenerator.generateLicense(
                    baseKey, validity, licenseProperties.getSigning().getPrivateKey());
            Files.write(licensePath, license.getBytes(StandardCharsets.UTF_8));

            
        } else {
            
        }
    }

    private void generateHardwareKeyFile() throws Exception {
        String hardwareKey = HardwareFingerprint.generate();
        File outputFile = new File(LICENSE_KEY_FILENAME);
        try (FileWriter writer = new FileWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write(hardwareKey);
        }
        
        
    }
}
