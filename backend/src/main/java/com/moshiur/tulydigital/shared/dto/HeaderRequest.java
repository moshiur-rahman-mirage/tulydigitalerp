package com.moshiur.tulydigital.shared.dto;

import lombok.Data;

import java.time.LocalDate;

import java.util.List;

@Data
public class HeaderRequest {
    private int zid;
    private String xcus;
    private String xgrnnum;
    private String xtrnxnum;
    private String xinvoicenumber;
    private String xstatussales;
//    private String
    private LocalDate xdate;
    private String xstatusdoc;
    private String zauserid;
    private String xorg;
    private String xpreparer;
    private String xstatusgrn;
    private String xstatus;
    private String xwh;
    private String xref;
    private String xnote;
    private List<DetailItemRequest> items;

}

