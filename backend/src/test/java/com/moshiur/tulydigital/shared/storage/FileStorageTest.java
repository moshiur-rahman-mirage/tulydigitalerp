package com.moshiur.tulydigital.shared.storage;

import com.moshiur.tulydigital.shared.storage.local.LocalFileStorage;
import com.moshiur.tulydigital.shared.storage.s3.S3FileStorage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void storesAndDownloadsFileFromDisk() throws Exception {
        LocalFileStorage storage = new LocalFileStorage(tempDir);
        byte[] content = {1, 2, 3};
        MockMultipartFile upload = new MockMultipartFile("file", "logo.png", "image/png", content);

        StoredFile storedFile = storage.upload(upload);

        assertTrue(storedFile.key().endsWith("_logo.png"));
        assertTrue(storedFile.size() == content.length);
        try (var input = storage.download(storedFile.key()).getInputStream()) {
            assertArrayEquals(content, input.readAllBytes());
        }
    }

    @Test
    void rejectsPathLikeStorageKeys() {
        LocalFileStorage storage = new LocalFileStorage(tempDir);

        assertThrows(IllegalArgumentException.class, () -> storage.download("../logo.png"));
    }

    @Test
    void requiresBucketWhenS3IsSelected() {
        assertThrows(IllegalArgumentException.class, () -> S3FileStorage.create(
            "", "us-east-1", "", "", false));
    }
}