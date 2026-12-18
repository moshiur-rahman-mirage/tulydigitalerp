package com.moshiur.tulydigital.shared.exception;

/**
 * A request breaks a business rule (missing store, duplicate item, unknown customer...).
 * Mapped to HTTP 400 with an {@code ApiResponse} carrying the message and the transaction key.
 */
public class BusinessRuleException extends RuntimeException {

    private final String transactionKey;

    public BusinessRuleException(String message) {
        this(message, "");
    }

    public BusinessRuleException(String message, String transactionKey) {
        super(message);
        this.transactionKey = transactionKey;
    }

    public BusinessRuleException(String message, String transactionKey, Throwable cause) {
        super(message, cause);
        this.transactionKey = transactionKey;
    }

    /** The document number the error refers to; may be empty or null for new documents. */
    public String getTransactionKey() {
        return transactionKey;
    }
}
