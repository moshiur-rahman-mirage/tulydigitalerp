package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;

@Entity
@Table(name = "paymentandcollection", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(PaymentAndCollectionId.class)
public class PaymentAndCollection extends BaseEntity {
    @Id
    private Integer zid;

    @Id
    private String xtrnnumber;

    @Column(name = "xdate")
    private Date xdate;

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
    private Date xprepdate;

    @Column(name = "xdiscamt")
    private BigDecimal xdiscamt;

    @Column(name = "xtype")
    private String xtype;
    private BigDecimal xlineamt;
}
