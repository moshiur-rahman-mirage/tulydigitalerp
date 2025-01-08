package com.moshiur.tulydigital.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ConfirmTrnDto {

    private int zid;
    private String zemail;
    private String user;
    private String position;
    private String tornum;
    private String xstatustor;
    private String status;
    private String wh;
    private String request;
    private String xgrnnum;
    private String xtrnxnum;
    private Date xdate;
    private String xwh;
    private int len;




}

