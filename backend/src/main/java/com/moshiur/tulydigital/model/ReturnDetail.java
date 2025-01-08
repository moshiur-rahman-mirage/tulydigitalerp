package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.ReturnDetailId;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "returndetail", schema = "public")
@IdClass(ReturnDetailId.class)
public class ReturnDetail {

    @Id
    @Column(name = "zid", nullable = false)
    private Integer zid;

    @Id
    @Column(name = "xtrnxnum", nullable = false)
    private String xtrnxnum;

    @Column(name = "xrow", nullable = false)
    private Integer xrow;

    @Column(name = "ztime")
    private LocalDateTime ztime;

    @Column(name = "zutime")
    private LocalDateTime zutime;

    @Column(name = "zauserid", length = 50)
    private String zauserid;

    @Column(name = "zuuserid", length = 50)
    private String zuuserid;

    @Column(name = "xitem", length = 50)
    private String xitem;

    private BigDecimal xqty;

    private BigDecimal xrate;

    private BigDecimal xlineamt;
}
