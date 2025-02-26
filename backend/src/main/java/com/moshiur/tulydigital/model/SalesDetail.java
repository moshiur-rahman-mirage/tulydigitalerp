package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.SalesDetailId;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
@IdClass(SalesDetailId.class)
@Table(name = "salesdetail", schema = "public") // Replace "your_table_name" with the actual table name
public class SalesDetail {


    @Id
    @Column(name = "zid", nullable = false)
    private Integer zid;

    @Id
    @Column(name = "xinvoicenumber", length = 50, nullable = false)
    private String xinvoicenumber;

    @Id
    @Column(name = "xrow", nullable = false)
    private Integer xrow;

    @Column(name = "xitem", length = 50)
    private String xitem;

    @Column(name = "xqty", precision = 20, scale = 3)
    private BigDecimal xqty;

    @Column(name = "xrate", precision = 20, scale = 3)
    private BigDecimal xrate;

    @Column(name = "xlineamt", precision = 20, scale = 2)
    private BigDecimal xlineamt;

    @Column(name="xsize")
    private String xsize;

}
