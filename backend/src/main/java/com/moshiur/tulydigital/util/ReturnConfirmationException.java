package com.moshiur.tulydigital.util;

public class ReturnConfirmationException extends RuntimeException {
    public ReturnConfirmationException(String message) {
        super(message);
    }

    public ReturnConfirmationException(String message, Throwable cause) {
        super(message, cause);
    }
}
