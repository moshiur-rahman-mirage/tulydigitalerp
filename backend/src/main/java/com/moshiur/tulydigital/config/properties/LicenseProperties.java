package com.moshiur.tulydigital.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "license")
public class LicenseProperties {

    private Key key = new Key();
    private Generated generated = new Generated();
    private Signing signing = new Signing();
    private int validity = 120;
    private String profile = "dev";

    @Getter
    @Setter
    public static class Key {
        private String file = "./LicenseKey.txt";
    }

    @Getter
    @Setter
    public static class Generated {
        private String file = "./License.key";
    }

    @Getter
    @Setter
    public static class Signing {
        private String privateKey = "";
    }
}