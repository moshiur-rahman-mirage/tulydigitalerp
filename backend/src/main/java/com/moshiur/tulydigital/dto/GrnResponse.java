package com.moshiur.tulydigital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;
@Data
public class GrnResponse {
    private String xgrnnum;
    private String xstatusdoc;
    private String xref;
    private String xorg;
    private String xcusdesc;
    private String xnote;
    private String xwh;
    private int zid;
    private String xcus;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date xdate;
    private String zauserid;
    private List<GrnDetailResponse> details;

    // Getters and Setters
    public String getXgrnnum() {
        return xgrnnum;
    }

    public void setXgrnnum(String xgrnnum) {
        this.xgrnnum = xgrnnum;
    }

    public String getXstatusdoc() {
        return xstatusdoc;
    }

    public void setXstatusdoc(String xstatusdoc) {
        this.xstatusdoc = xstatusdoc;
    }

    public String getXref() {
        return xref;
    }

    public void setXref(String xref) {
        this.xref = xref;
    }

    public String getXorg() {
        return xorg;
    }

    public void setXorg(String xorg) {
        this.xorg = xorg;
    }

    public String getXnote() {
        return xnote;
    }

    public void setXnote(String xnote) {
        this.xnote = xnote;
    }

    public String getXwh() {
        return xwh;
    }

    public void setXwh(String xwh) {
        this.xwh = xwh;
    }

    public int getZid() {
        return zid;
    }

    public void setZid(int zid) {
        this.zid = zid;
    }

    public String getXcus() {
        return xcus;
    }

    public void setXcus(String xcus) {
        this.xcus = xcus;
    }

    public Date getXdate() {
        return xdate;
    }

    public void setXdate(Date xdate) {
        this.xdate = xdate;
    }

    public String getZauserid() {
        return zauserid;
    }

    public void setZauserid(String zauserid) {
        this.zauserid = zauserid;
    }

    public List<GrnDetailResponse> getDetails() {
        return details;
    }

    public void setDetails(List<GrnDetailResponse> details) {
        this.details = details;
    }
}

