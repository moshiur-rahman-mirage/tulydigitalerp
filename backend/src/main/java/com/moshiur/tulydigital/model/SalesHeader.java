package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;


@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@IdClass(SalesHeaderId.class)
@Table(name = "salesheader", schema = "public")
public class SalesHeader extends BaseEntity {

    @Id
    @Column(name = "zid", nullable = false)
    private Integer zid;

    @Id
    @Column(name = "xinvoicenumber", length = 50, nullable = false)
    private String xinvoicenumber;

    @Column(name = "xdate")
    private LocalDate xdate;

    @Column(name = "xstatussales", length = 50)
    private String xstatussales;


    @Column(name = "xref", length = 50)
    private String xref;

    @Column(name = "xnote", length = 5000)
    private String xnote;

    @Column(name = "xwh", length = 50)
    private String xwh;

    @Column(name = "xstatusap", length = 50)
    private String xstatusap;

    @Column(name = "xdiscf", precision = 20, scale = 2)
    private BigDecimal xdiscf;

    @Column(name = "xcus", length = 250)
    private String xcus;

    @Column(name = "xprepdate")
    private LocalDate xprepdate;

    @Column(name = "xdiscamt", precision = 20, scale = 4)
    private BigDecimal xdiscamt;

    private String xtype;

}
