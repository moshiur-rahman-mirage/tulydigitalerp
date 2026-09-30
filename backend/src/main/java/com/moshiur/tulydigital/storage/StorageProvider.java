package com.moshiur.tulydigital.storage;

import com.moshiur.tulydigital.config.properties.FileProperties;
import com.moshiur.tulydigital.storage.local.LocalFileStorage;
import com.moshiur.tulydigital.storage.s3.S3FileStorage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

@Configuration(proxyBeanMethods = false)
public class StorageProvider {

    @Bean
        public FileStorage fileStorage(FileProperties fileProperties) {
        FileProperties.Storage storage = fileProperties.getStorage();
        FileProperties.S3 s3 = storage.getS3();
        return switch (storage.getProvider().trim().toLowerCase(Locale.ROOT)) {
            case "disk", "local" -> new LocalFileStorage(
                java.nio.file.Path.of(fileProperties.getServer().getPath()));
            case "s3" -> S3FileStorage.create(
                s3.getBucket(), s3.getRegion(), s3.getPrefix(), s3.getEndpoint(), s3.isPathStyleAccess());
            default -> throw new IllegalArgumentException(
                "file.storage.provider must be 'disk', 'local' or 's3' but was '"
                    + storage.getProvider() + "'");
        };
    }
}