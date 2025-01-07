package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.ReceiveHeaderId;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.Date;

@Entity
@Data
@Table(name = "receiveheader")
@IdClass(ReceiveHeaderId.class)
public class Receiveheader {

    private LocalDateTime ztime;
    private LocalDateTime zutime;
    private String zauserid;
    private String zuuserid;
    @Id
    @Column(name = "zid")
    private int zid;
    @Id
    @Column(name = "xgrnnum")
    private String xgrnnum;
    private Date xdate;
    private String xstatusgrn;
    private String xref;
    private String xnote;
    private String xwh;
    private String xstatusap;
    private BigDecimal xdiscf;
    private String xcus;
    private Date xprepdate;

    public Receiveheader() {

    }
}

