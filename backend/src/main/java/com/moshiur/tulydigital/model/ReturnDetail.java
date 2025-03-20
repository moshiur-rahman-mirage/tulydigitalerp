package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.ReturnDetailId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "returndetail", schema = "public")
@IdClass(ReturnDetailId.class)
public class ReturnDetail extends BaseEntity {

    @Id
    @Column(name = "zid", nullable = false)
    private Integer zid;

    @Id
    @Column(name = "xtrnxnum", nullable = false)
    private String xtrnxnum;

    @Column(name = "xrow", nullable = false)
    private Integer xrow;


    @Column(name = "xitem", length = 50)
    private String xitem;

    private BigDecimal xqty;

    private BigDecimal xrate;

    private BigDecimal xlineamt;
}
