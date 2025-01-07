package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PogrndetailId;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "receivedetail")
@IdClass(PogrndetailId.class)
public class Receivedetail {

    @Column(name = "ztime")
    private LocalDateTime ztime;

    @Column(name = "zutime")
    private LocalDateTime zutime;

    @Column(name = "zauserid")
    private String zauserid;

    @Column(name = "zuuserid")
    private String zuuserid;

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