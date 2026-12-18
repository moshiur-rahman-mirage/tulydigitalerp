package com.moshiur.tulydigital.masterdata.dto;

import lombok.Data;

import java.time.LocalDate;


@Data
public class EmployeeDTO {
    private int zid;
    private String xstaff;
    private String xname;
    private String xdeptname;
    private String xdesignation;
    private String xmobile;
    private String xhomephone;
    private String xmadd;
    private String xpadd;
    private LocalDate xbirthdate;
    private String xnid;
    private Boolean is_active;

    public EmployeeDTO(int zid, String xstaff, String xname, String xdeptname, String xdesignation,
                       String xmobile, String xhomephone, String xmadd, String xpadd,
                       LocalDate xbirthdate, String xnid, boolean is_active) {
        this.zid = zid;
        this.xstaff = xstaff;
        this.xname = xname;
        this.xdeptname = xdeptname;
        this.xdesignation = xdesignation;
        this.xmobile = xmobile;
        this.xhomephone = xhomephone;
        this.xmadd = xmadd;
        this.xpadd = xpadd;
        this.xbirthdate = xbirthdate;
        this.xnid = xnid;
        this.is_active = is_active;
    }
}
