package com.moshiur.tulydigital.identity.dto;

import lombok.Data;

@Data
public class XusersDTO {
    private Integer zid;
    private String xstaff;
    private String xpassword;
    private String xpasswordold;
    private String xpasswordnew;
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
