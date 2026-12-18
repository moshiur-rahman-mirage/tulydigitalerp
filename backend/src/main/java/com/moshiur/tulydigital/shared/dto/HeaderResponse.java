package com.moshiur.tulydigital.shared.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.List;
@Data
public class HeaderResponse {
    private String xgrnnum;
    private String xstatusdoc;
    private String xstatus;
    private String xstatusgrn;
    private String xvoucher;
    private int xsign;
    private String xtrnxnum;
    private String xinvoicenumber;
    private String xtypetrn;
    private String xref;
    private String xorg;
    private String xcusdesc;
    private String xtrnnumber;
    private String xnote;
    private String xwh;
    private String xmadd;
    private String address;
    private String cusphone;
    private String xadjtype;
    private BigDecimal xlineamt;
    private int zid;
    private String xcus;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private LocalDate xdate;
    private String zauserid;
    private List<DetailResponse> details;

}

