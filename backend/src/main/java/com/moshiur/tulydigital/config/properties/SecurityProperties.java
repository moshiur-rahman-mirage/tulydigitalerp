package com.moshiur.tulydigital.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private boolean enabled = true;
    private Jwt jwt = new Jwt();

    @Getter
    @Setter
    public static class Jwt {
        private String secret = "";
        private Duration expiration = Duration.ofHours(10);
    }
}