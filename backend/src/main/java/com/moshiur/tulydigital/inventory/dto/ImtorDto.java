package com.moshiur.tulydigital.inventory.dto;


import lombok.Data;

import java.time.LocalDate;

@Data
public class ImtorDto {
    int zid;
    int xrow;
    String xtornum;
    LocalDate xdate;
    String xfwh;
    String xfwhdesc;
    String xtwh;
    String xtwhdesc;
    String xstatustor;
    String xlong;
    String xitem;
    String xitemname;

    String xname;
    String zauserid;


    public ImtorDto(){

    }

    public ImtorDto(int zid, String xtornum, LocalDate xdate, String xfwh, String xfwhdesc,String xstatustor) {
        this.zid = zid;
        this.xtornum = xtornum;
        this.xdate = xdate;
        this.xfwh = xfwh;
        this.xfwhdesc = xfwhdesc;
        this.xstatustor = xstatustor;
    }


    public ImtorDto(int zid, String xtornum, LocalDate xdate, String xfwh, String xfwhdesc, String xstatustor, String xname) {
        this.zid = zid;
        this.xtornum = xtornum;
        this.xdate = xdate;
        this.xfwh = xfwh;
        this.xfwhdesc = xfwhdesc;
        this.xstatustor = xstatustor;
        this.xname = xname;
    }

    public ImtorDto(int zid, String xtornum, LocalDate xdate, String xfwh, String xfwhdesc, String xtwh, String xtwhdesc, String xstatustor, String xlong) {
        this.zid = zid;
        this.xtornum = xtornum;
        this.xdate = xdate;
        this.xfwh = xfwh;
        this.xfwhdesc = xfwhdesc;
        this.xtwh = xtwh;
        this.xtwhdesc = xtwhdesc;
        this.xstatustor = xstatustor;
        this.xlong = xlong;
    }

}
