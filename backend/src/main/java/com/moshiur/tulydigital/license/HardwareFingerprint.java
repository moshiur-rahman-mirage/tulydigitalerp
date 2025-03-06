package com.moshiur.tulydigital.license;

import oshi.SystemInfo;
import oshi.hardware.ComputerSystem;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.hardware.CentralProcessor;

import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;

public class HardwareFingerprint {

    public static String generate() throws Exception {
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();
        CentralProcessor processor = hal.getProcessor();
        String cpuId = processor.getProcessorIdentifier().getProcessorID();
        ComputerSystem system = hal.getComputerSystem();
        String baseboardSerial = system.getBaseboard().getSerialNumber();
        String systemUUID = system.getHardwareUUID();
        // Combine into a unique string
        String composite = String.join("|",
                cpuId,
                baseboardSerial,
                (systemUUID != null ? systemUUID : "UNKNOWN_UUID")
        );

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(composite.getBytes());

        return Base64.getEncoder().encodeToString(hash);
    }
}
