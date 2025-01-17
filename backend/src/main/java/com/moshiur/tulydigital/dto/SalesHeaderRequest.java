package com.moshiur.tulydigital.dto;


import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

public class SalesHeaderRequest {
    private Integer zid;
    private String xinvoicenumber;
    private String xref;
    private String xnote;
    private String xwh;
    private String xcus;
    private Date xdate;
    private String xtype;
    private List<SalesDetailItemRequest> items;

    // Getters and Setters
    public Integer getZid() {
        return zid;
    }

    public void setZid(Integer zid) {
        this.zid = zid;
    }

    public String getXref() {
        return xref;
    }

    public void setXref(String xref) {
        this.xref = xref;
    }

    public void setXinvoicenumber(String xinvoicenumber){
        this.xinvoicenumber=xinvoicenumber;
    }
    public String getXinvoicenumber(){
        return xinvoicenumber;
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

    public String getXcus() {
        return xcus;
    }

    public void setXcus(String xcus) {
        this.xcus = xcus;
    }

    public Date getXdate() {
        return xdate;
    }

    public void setXtype(String xtype){
        this.xtype=xtype;
    }
    public String getXtype(){
        return xtype;
    }

    public void setXdate(Date xdate) {
        this.xdate = xdate;
    }

    public List<SalesDetailItemRequest> getItems() {
        return items;
    }

    public void setItems(List<SalesDetailItemRequest> items) {
        this.items = items;
    }
}
