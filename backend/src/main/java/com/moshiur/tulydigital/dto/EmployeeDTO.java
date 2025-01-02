package com.moshiur.tulydigital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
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
    private Date xbirthdate;
    private String xnid;
    private boolean is_active;

}
