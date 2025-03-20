package com.moshiur.tulydigital.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.moshiur.tulydigital.id.ReceiveHeaderId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.math.BigDecimal;
import java.time.LocalDate;


@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@Table(name = "receiveheader")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // Add this line
@IdClass(ReceiveHeaderId.class)
public class Receiveheader extends BaseEntity {

    @Id
    @Column(name = "zid")
    private int zid;
    @Id
    @Column(name = "xgrnnum")
    private String xgrnnum;
    private LocalDate xdate;
    private String xstatusgrn;
    private String xref;
    private String xnote;
    private String xwh;
    private String xstatusap;
    private BigDecimal xdiscf;
    private String xcus;
    private String xtrnnum;
    private LocalDate xprepdate;
    public Receiveheader() {

    }
}

