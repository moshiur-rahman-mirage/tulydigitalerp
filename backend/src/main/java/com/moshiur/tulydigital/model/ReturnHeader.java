package com.moshiur.tulydigital.model;
import com.moshiur.tulydigital.id.ReturnHeaderId;
import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

@Data
@Entity
@IdClass(ReturnHeaderId.class)
@Table(name = "returnheader")
public class ReturnHeader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zid")
    private Integer zid;

    @Column(name = "xtrnxnum", nullable = false)
    private String xtrnxnum;

    @Column(name = "ztime")
    private Timestamp ztime;

    @Column(name = "zutime")
    private Timestamp zutime;

    @Column(name = "zauserid", length = 50)
    private String zauserid;

    @Column(name = "zuuserid", length = 50)
    private String zuuserid;

    @Column(name = "xdate")
    private Timestamp xdate;

    @Column(name = "xstatus", length = 50)
    private String xstatus;

    @Column(name = "xref", length = 50)
    private String xref;

    @Column(name = "xnote", length = 5000)
    private String xnote;

    @Column(name = "xwh", length = 50)
    private String xwh;

    @Column(name = "xstatusap", length = 50)
    private String xstatusap;

    @Column(name = "xdiscf", precision = 20, scale = 2)
    private Double xdiscf;

    @Column(name = "xcus", length = 250)
    private String xcus;

    @Column(name = "xprepdate")
    private Timestamp xprepdate;
}
