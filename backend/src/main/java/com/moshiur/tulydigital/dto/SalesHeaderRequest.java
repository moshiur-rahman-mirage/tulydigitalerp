package com.moshiur.tulydigital.dto;


import lombok.Data;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.List;

@Data
public class SalesHeaderRequest {
    private Integer zid;
    private String xinvoicenumber;
    private String xref;
    private String xnote;
    private String xwh;
    private String xcus;
    private LocalDate xdate;
    private String xtype;
    private List<SalesDetailItemRequest> items;



    public List<SalesDetailItemRequest> getItems() {
        return items;
    }

    public void setItems(List<SalesDetailItemRequest> items) {
        this.items = items;
    }
}
