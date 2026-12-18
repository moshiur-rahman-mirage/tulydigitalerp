package com.moshiur.tulydigital.shared.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;

public interface FileStorage {

    /** Stores the upload under a generated key. */
    StoredFile upload(MultipartFile file) throws IOException;

    /**
     * @throws FileNotFoundException if no file exists for the key
     * @throws IllegalArgumentException if the key is malformed
     */
    Resource download(String key) throws IOException;

    /** Idempotent: deleting a missing key is not an error. */
    void delete(String key) throws IOException;
}