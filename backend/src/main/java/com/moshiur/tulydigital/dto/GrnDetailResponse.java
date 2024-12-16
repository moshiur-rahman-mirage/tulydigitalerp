package com.moshiur.tulydigital.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GrnDetailResponse {
    private String xitem;
    private String xdesc;
    private BigDecimal xqtygrn;
    private BigDecimal xrate;
    private BigDecimal xlineamt;


}

