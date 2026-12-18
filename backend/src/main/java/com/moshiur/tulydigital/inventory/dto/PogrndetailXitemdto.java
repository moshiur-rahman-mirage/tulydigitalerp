package com.moshiur.tulydigital.inventory.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;


@Data
public class PogrndetailXitemdto {
    private int zid;
    private String xgrnnum;
    private int xrow;
    private String xitem;
    private String xdesc;
    private LocalDate xdateexp;
    private String xbatch;
    private BigDecimal xqtygrn;
    private BigDecimal xrategrn;
    private BigDecimal xlineamt;


    public PogrndetailXitemdto() {
    }

    public PogrndetailXitemdto(int zid, String xgrnnum, int xrow, String xitem, String xdesc, LocalDate xdateexp, String xbatch, BigDecimal xqtygrn, BigDecimal xrategrn, BigDecimal xlineamt) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
        this.xrow = xrow;
        this.xitem = xitem;
        this.xdesc = xdesc;
        this.xdateexp = xdateexp;
        this.xbatch = xbatch;
        this.xqtygrn = xqtygrn;
        this.xrategrn = xrategrn;
        this.xlineamt = xlineamt;
    }



    public PogrndetailXitemdto(int zid, String xgrnnum, int xrow, String xitem, String xdesc) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
        this.xrow = xrow;
        this.xitem = xitem;
        this.xdesc = xdesc;
    }

}
