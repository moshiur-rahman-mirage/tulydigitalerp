package com.moshiur.tulydigital.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class ConfigController {

    // This can be customized via application.properties
    @Value("${external.config.path:./config.json}")
    private String configFilePath;

    @GetMapping("/api/config")
    public ResponseEntity<String> getConfig() {
        try {
            Path path = Paths.get(configFilePath);
            String configJson = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            return ResponseEntity.ok(configJson);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Configuration not found.\"}");
        }
    }
}

