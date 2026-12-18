package com.moshiur.tulydigital.shared.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DetailResponse {
    private String xitem;
    private String xdesc;
    private BigDecimal xqtygrn;
    private String xunitpur;
    private BigDecimal xqty;
    private BigDecimal xrate;
    private BigDecimal xlineamt;


}

