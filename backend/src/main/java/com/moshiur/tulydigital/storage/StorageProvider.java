package com.moshiur.tulydigital.storage;

import com.moshiur.tulydigital.storage.local.LocalFileStorage;
import com.moshiur.tulydigital.storage.s3.S3FileStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.Locale;

@Configuration(proxyBeanMethods = false)
public class StorageProvider {

    @Bean
    public FileStorage fileStorage(
            @Value("${file.storage.provider:disk}") String provider,
            @Value("${file.server.path:/app/uploads}") String diskRoot,
            @Value("${file.storage.s3.bucket:}") String bucket,
            @Value("${file.storage.s3.region:us-east-1}") String region,
            @Value("${file.storage.s3.prefix:}") String prefix,
            @Value("${file.storage.s3.endpoint:}") String endpoint,
            @Value("${file.storage.s3.path-style-access:false}") boolean pathStyleAccess) {
        return switch (provider.trim().toLowerCase(Locale.ROOT)) {
            case "disk", "local" -> new LocalFileStorage(Path.of(diskRoot));
            case "s3" -> S3FileStorage.create(bucket, region, prefix, endpoint, pathStyleAccess);
            default -> throw new IllegalArgumentException(
                    "file.storage.provider must be 'disk', 'local' or 's3' but was '" + provider + "'");
        };
    }
}