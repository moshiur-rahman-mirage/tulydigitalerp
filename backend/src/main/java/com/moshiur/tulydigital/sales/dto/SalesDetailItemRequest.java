package com.moshiur.tulydigital.sales.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalesDetailItemRequest {
    private String xitem;
    private BigDecimal xqty;
    private BigDecimal xrate;
    private String xsize;

}
