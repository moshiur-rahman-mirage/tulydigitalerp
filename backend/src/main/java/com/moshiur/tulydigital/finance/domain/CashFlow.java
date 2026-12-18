package com.moshiur.tulydigital.finance.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cash_flows")
@IdClass(CashFlow.CashFlowId.class)
public class CashFlow {

    @Id
    @Column(name = "zid", nullable = false)
    private Integer zid;

    @Id
    @Column(name = "xvoucher", nullable = false)
    private String xvoucher;

    @Column(name = "ztime")
    private LocalDateTime ztime;

    @Column(name = "zutime")
    private LocalDateTime zutime;

    @Column(name = "zuuserid")
    private String zuuserid;

    @Column(name = "zauserid")
    private String zauserid;

    @Column(name = "xcus")
    private String xcus;

    @Column(name = "xdate")
    private LocalDate xdate;

    @Column(name = "xprime", precision = 19, scale = 4)
    private BigDecimal xprime;

    @Column(name = "xnote")
    private String xnote;

    @Column(name = "xsign")
    private Integer xsign;

    @Column(name = "xbalprime", precision = 19, scale = 4)
    private BigDecimal xbalprime;

    @Column(name = "xwh")
    private String xwh;

    @Column(name = "xdatedue")
    private LocalDate xdatedue;

    @Column(name = "xtype")
    private String xtype;

    @Column(name = "xtypetrn")
    private String xtypetrn;

    @Column(name = "xgrnnum")
    private String xgrnnum;

    @Column(name = "xcur", length = 3)
    private String xcur;

    @Column(name = "xexch", precision = 19, scale = 4)
    private BigDecimal xexch;

    @Column(name = "xbase", precision = 19, scale = 4)
    private BigDecimal xbase;

    // Composite ID class
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CashFlowId implements Serializable {
        private Integer zid;
        private String xvoucher;
    }
}
