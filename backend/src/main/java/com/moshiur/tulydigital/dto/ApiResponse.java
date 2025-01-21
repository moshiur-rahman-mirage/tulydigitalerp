package com.moshiur.tulydigital.dto;

public class ApiResponse {
    private String xtrnnumber;
    private String message;

    public ApiResponse(String xtrnnumber, String message) {
        this.xtrnnumber = xtrnnumber;
        this.message = message;
    }
    public String getXtrnnumber() {
        return xtrnnumber;
    }

    public void setXtrnnumber(String xtrnnumber) {
        this.xtrnnumber = xtrnnumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}