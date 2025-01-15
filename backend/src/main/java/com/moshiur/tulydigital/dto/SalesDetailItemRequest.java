package com.moshiur.tulydigital.dto;

import java.math.BigDecimal;

public class SalesDetailItemRequest {
    private String xitem;
    private BigDecimal xqty;
    private BigDecimal xrate;

    // Getters and Setters
    public String getXitem() {
        return xitem;
    }

    public void setXitem(String xitem) {
        this.xitem = xitem;
    }

    public BigDecimal getXqty() {
        return xqty;
    }

    public void setXqty(BigDecimal xqty) {
        this.xqty = xqty;
    }

    public BigDecimal getXrate() {
        return xrate;
    }

    public void setXrate(BigDecimal xrate) {
        this.xrate = xrate;
    }
}
