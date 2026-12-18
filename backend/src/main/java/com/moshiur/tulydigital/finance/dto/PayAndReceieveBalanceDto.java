package com.moshiur.tulydigital.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayAndReceieveBalanceDto {
    private Integer zid;
    private String xtrnnumber;
    private LocalDate xdate;
    private String xstatus;
    private String xref;
    private String xnote;
    private String xwh;
    private String xorg;
    private String xstatusap;
    private BigDecimal xdiscf;
    private String xcus;
    private LocalDate xprepdate;
    private BigDecimal xdiscamt;
    private String xtype;
    private String xadjtype;
    private BigDecimal xlineamt;


    public PayAndReceieveBalanceDto(Integer zid, String xtrnnumber, LocalDate xdate, String xstatus, String xwh, String xcus, String xorg, String xtype, BigDecimal xlineamt) {
        this.zid = zid;
        this.xtrnnumber = xtrnnumber;
        this.xdate = xdate;
        this.xstatus = xstatus;
        this.xwh = xwh;
        this.xcus = xcus;
        this.xorg=xorg;
        this.xtype = xtype;
        this.xlineamt = xlineamt;
    }
}
