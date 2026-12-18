package com.moshiur.tulydigital.inventory.dto;



import lombok.Data;

import java.time.LocalDate;


@Data
public class ConfirmImtorDto {
    int zid;
    String user;
    String xposition;
    String xtornum;
    LocalDate xdate;
    String xfwh;
    String xtwh;
    String xstatustor;
    String xtype;
    int len;


}


