package com.moshiur.tulydigital.shared.exception;

/**
 * A requested record does not exist. Mapped to HTTP 404 with the message shown to the user.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
