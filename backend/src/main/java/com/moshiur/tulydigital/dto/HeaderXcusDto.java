package com.moshiur.tulydigital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;



@Data
public class HeaderXcusDto {
    private int zid;
    private String xgrnnum;
    private String xtrnxnum;
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MMM-yyyy")
    private LocalDate xdate;
    private String xcus;
    private String xorg;
    private String xlong;
    private String xname;
    private String xnote;
    private String xref;
    private String xwh;
    private String xstatusgrn;
    private String xstatussales;
    private String xstatus;
    private String zauserid;
    private String xinvoicenumber;


    public HeaderXcusDto(int zid, String xgrnnum, LocalDate xdate, String xcus, String xorg, String xwh,
                          String xstatusgrn, String zauserid, String xname) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
        this.xdate = xdate;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xwh = xwh;
        this.xstatusgrn = xstatusgrn;
        this.zauserid = zauserid;
        this.xname=xname;
    }


    public HeaderXcusDto(int zid, String xgrnnum, LocalDate xdate, String xcus, String xorg, String xwh,
                         String xstatusgrn, String zauserid) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
        this.xdate = xdate;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xwh = xwh;
        this.xstatusgrn = xstatusgrn;
        this.zauserid = zauserid;
    }

    public HeaderXcusDto(int zid,String xtrnxnum, String xgrnnum, LocalDate xdate, String xcus, String xorg, String xwh,
                        String xlong, String xstatus, String zauserid) {
        this.zid = zid;
        this.xtrnxnum=xtrnxnum;
        this.xgrnnum = xgrnnum;
        this.xdate = xdate;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xwh = xwh;
        this.xlong=xlong;
        this.xstatus = xstatus;
        this.zauserid = zauserid;
    }

    public HeaderXcusDto(int zid,String xinvoicenumber,  LocalDate xdate, String xcus, String xorg, String xwh,
                          String xstatussales,String xnote,String xref, String zauserid) {
        this.zid = zid;
        this.xinvoicenumber=xinvoicenumber;
        this.xdate = xdate;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xwh = xwh;
        this.xstatussales = xstatussales;
        this.xnote=xnote;
        this.xref=xref;
        this.zauserid = zauserid;
    }



    public HeaderXcusDto(int zid, String xgrnnum) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
    }
    public HeaderXcusDto() {
    }

}
