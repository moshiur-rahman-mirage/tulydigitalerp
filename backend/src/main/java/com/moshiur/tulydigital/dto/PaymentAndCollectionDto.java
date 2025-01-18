package com.moshiur.tulydigital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAndCollectionDto {
    private Integer zid;
    private String xtrnnumber;
    private Date xdate;
    private String xstatus;
    private String xref;
    private String xnote;
    private String xwh;
    private String xstatusap;
    private BigDecimal xdiscf;
    private String xcus;
    private Date xprepdate;
    private BigDecimal xdiscamt;
    private String xtype;
    private BigDecimal xlineamt;
}
