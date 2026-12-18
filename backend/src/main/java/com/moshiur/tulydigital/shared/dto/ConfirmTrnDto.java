package com.moshiur.tulydigital.shared.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;


@Data
@ToString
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
    @JsonProperty("xtrnxnum")
    private String xtrnxnum;
    private LocalDate xdate;
    private String xwh;
    private int len;




}

