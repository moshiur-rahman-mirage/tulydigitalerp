package com.moshiur.tulydigital.identity.dto;

import lombok.ToString;

import lombok.Data;

@Data
public class XusersDTO {
    private Integer zid;
    private String xstaff;
    @ToString.Exclude
    private String xpassword;
    @ToString.Exclude
    private String xpasswordold;
    @ToString.Exclude
    private String xpasswordnew;
    @ToString.Exclude
    private String xpasswordconfirm;
    private String zemail;
    private String xrole;

    public XusersDTO(Integer zid, String xstaff, String xpassword, String zemail, String xrole) {
        this.zid = zid;
        this.xstaff = xstaff;
        this.xpassword = xpassword;
        this.zemail = zemail;
        this.xrole = xrole;
    }
}
