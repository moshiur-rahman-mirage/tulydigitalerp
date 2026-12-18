package com.moshiur.tulydigital.finance.domain;

import com.moshiur.tulydigital.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.math.BigDecimal;
import java.time.LocalDate;

    @EqualsAndHashCode(callSuper = true)
    @Data
    @MappedSuperclass
    public class PaymentAndAdjustmentBase extends BaseEntity {

        @Column(name = "xdate")
        private LocalDate xdate;

        @Column(name = "xstatus")
        private String xstatus;

        @Column(name = "xref")
        private String xref;

        @Column(name = "xnote")
        private String xnote;

        @Column(name = "xwh")
        private String xwh;

        @Column(name = "xstatusap")
        private String xstatusap;

        @Column(name = "xdiscf")
        private BigDecimal xdiscf;

        @Column(name = "xcus")
        private String xcus;

        @Column(name = "xprepdate")
        private LocalDate xprepdate;

        @Column(name = "xdiscamt")
        private BigDecimal xdiscamt;

        @Column(name = "xtype")
        private String xtype;

        @Column(name = "xlineamt")
        private BigDecimal xlineamt;
    }


