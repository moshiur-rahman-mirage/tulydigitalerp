package com.moshiur.tulydigital.inventory.dto;

import lombok.Data;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

@Data
public class GrnUpdateRequest {
    private int zid;
    private String xgrnnum;
    private String xstatusdoc;
    private String xref;
    private String xorg;
    private String xnote;
    private String xwh;
    private String xcus;
    private LocalDate xdate;
    private String zauserid;
    private List<GrnItemUpdate> items;

    // Getters and setters
@Data
public static class GrnItemUpdate {
     private int zid;
        private String xgrnnum;
        private int xrow;
        private String xitem;
        private BigDecimal xqtygrn;
        private BigDecimal xrate;
        private BigDecimal xlineamt;


    }
}

