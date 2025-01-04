package com.moshiur.tulydigital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
@Data
public class PogrnheaderXcusdto {
    private int zid;
    private String xgrnnum;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MMM-yyyy")
    private Date xdate;
    private String xcus;
    private String xorg;
    private String xname;
    private String xwh;
    private String xlong;
    private String xstatusgrn;
    private String zauserid;

    public PogrnheaderXcusdto(int zid, String xgrnnum, Date xdate, String xcus, String xorg, String xwh,
                              String xlong, String xstatusgrn, String zauserid,String xname) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
        this.xdate = xdate;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xwh = xwh;
        this.xlong = xlong;
        this.xstatusgrn = xstatusgrn;
        this.zauserid = zauserid;
        this.xname=xname;
    }


    public PogrnheaderXcusdto(int zid, String xgrnnum) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
    }
    public PogrnheaderXcusdto() {
    }

}
