package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PogrndetailId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "receivedetail")
@ToString
@IdClass(PogrndetailId.class)
public class Receivedetail extends BaseEntity {


    @Id
    @Column(name = "zid")
    private int zid;

    @Id
    @Column(name = "xgrnnum")
    private String xgrnnum;

    @Id
    @Column(name = "xrow")
    private int xrow;

    @Column(name = "xitem")
    private String xitem;

    @Column(name = "xqtygrn")
    private BigDecimal xqtygrn;

    @Column(name = "xrate")
    private BigDecimal xrate;

    @Column(name = "xlineamt")
    private BigDecimal xlineamt;

    @Column(name = "xrategrn")
    private BigDecimal xrategrn;

    public Receivedetail() {
        // Default constructor
    }
}