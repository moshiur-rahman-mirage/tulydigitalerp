package com.moshiur.tulydigital.license;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;

import java.util.Base64;
import java.security.MessageDigest;

public class HardwareFingerprint {

    public static String generate() throws Exception {
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();

        // Collect unique identifiers
        String cpuId = hal.getProcessor().getProcessorIdentifier().getProcessorID();
        String mac = hal.getNetworkIFs().get(0).getMacaddr();
        String baseboard = hal.getComputerSystem().getBaseboard().getSerialNumber();

        // Create composite string
        String composite = String.join("|", cpuId, mac, baseboard);

        // Create SHA-256 hash
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(composite.getBytes());

        return Base64.getEncoder().encodeToString(hash);
    }
}
