package com.moshiur.tulydigital.model;
import com.moshiur.tulydigital.id.ReturnHeaderId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@IdClass(ReturnHeaderId.class)
@Table(name = "returnheader")
public class Returnheader extends BaseEntity {

    @Id
    @Column(name = "zid")
    private Integer zid;

    @Column(name = "xtrnxnum", nullable = false)
    private String xtrnxnum;


    @Column(name = "xdate")
    private LocalDate xdate;

    @Column(name = "xstatus", length = 50)
    private String xstatus;

    private String xgrnnum;

    @Column(name = "xref", length = 50)
    private String xref;

    @Column(name = "xnote", length = 5000)
    private String xnote;

    @Column(name = "xwh", length = 50)
    private String xwh;

    @Column(name = "xstatusap", length = 50)
    private String xstatusap;

    private Double xdiscf;

    @Column(name = "xcus", length = 250)
    private String xcus;

    @Column(name = "xprepdate")
    private LocalDate xprepdate;
}
