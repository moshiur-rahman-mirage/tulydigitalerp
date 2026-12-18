package com.moshiur.tulydigital.shared.web;

public class ApiResponse {
    private String transactionKey;
    private String message;

    public ApiResponse(String transactionKey, String message) {
        this.transactionKey = transactionKey;
        this.message = message;
    }

    // Getter and Setter
    public String getTransactionKey() {
        return transactionKey;
    }

    public void setTransactionKey(String transactionKey) {
        this.transactionKey = transactionKey;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
