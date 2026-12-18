package com.moshiur.tulydigital.shared.storage.local;

import com.moshiur.tulydigital.shared.storage.FileStorage;
import com.moshiur.tulydigital.shared.storage.StorageKeys;
import com.moshiur.tulydigital.shared.storage.StoredFile;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LocalFileStorage implements FileStorage {

    private final Path root;

    public LocalFileStorage(Path root) {
        this.root = root.toAbsolutePath().normalize();
        try {
            // Once at startup instead of on every upload; also fails fast on bad config.
            Files.createDirectories(this.root);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create storage root: " + this.root, e);
        }
    }

    @Override
    public StoredFile upload(MultipartFile file) throws IOException {
        StoredFile storedFile = StoredFile.fromUpload(file);
        Path destination = resolve(storedFile.key());
        try {
            file.transferTo(destination);
        } catch (IOException | RuntimeException e) {
            // Don't leave half-written files behind.
            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
        return storedFile;
    }

    @Override
    public Resource download(String key) throws IOException {
        Path path = resolve(key);
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new FileNotFoundException(key);
        }
        // FileSystemResource knows contentLength/lastModified/filename cheaply.
        return new FileSystemResource(path);
    }

    @Override
    public void delete(String key) throws IOException {
        Files.deleteIfExists(resolve(key));
    }

    private Path resolve(String key) throws IOException {
        StorageKeys.validate(key);
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) { // defence in depth
            throw new IOException("Invalid file key");
        }
        return path;
    }
}