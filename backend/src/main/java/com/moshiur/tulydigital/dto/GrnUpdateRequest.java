package com.moshiur.tulydigital.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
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
    private Date xdate;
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

