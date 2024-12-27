package com.moshiur.tulydigital.dto;

import lombok.Data;

@Data
public class PartyDTO {
    private Integer zid;
    private String xcus;
    private String xorg;
    private String xmadd;
    private String xmobile;
    private String xphone;
    private String xtype;
    private String xgtype;
    private String xemail;
    private String xcontact;
    private String xcontactmobile;

    public PartyDTO(Integer zid, String xcus, String xorg, String xmadd, String xmobile, String xphone, String xtype, String xgtype, String xemail, String xcontact, String xcontactmobile) {
        this.zid = zid;
        this.xcus = xcus;
        this.xorg = xorg;
        this.xmadd = xmadd;
        this.xmobile = xmobile;
        this.xphone = xphone;
        this.xtype = xtype;
        this.xgtype = xgtype;
        this.xemail = xemail;
        this.xcontact = xcontact;
        this.xcontactmobile = xcontactmobile;
    }
}
