package com.moshiur.tulydigital.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "file")
public class FileProperties {

    private String uploadDir = "images";
    private Server server = new Server();
    private Storage storage = new Storage();

    @Getter
    @Setter
    public static class Server {
        private String path = "./uploads";
    }

    @Getter
    @Setter
    public static class Storage {
        private String provider = "disk";
        private S3 s3 = new S3();
    }

    @Getter
    @Setter
    public static class S3 {
        private String bucket = "";
        private String region = "us-east-1";
        private String prefix = "";
        private String endpoint = "";
        private boolean pathStyleAccess;
    }
}