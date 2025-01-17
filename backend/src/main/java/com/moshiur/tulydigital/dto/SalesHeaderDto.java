package com.moshiur.tulydigital.dto;


import com.moshiur.tulydigital.model.Receiveheader;
import com.moshiur.tulydigital.model.Returnheader;
import com.moshiur.tulydigital.model.SalesHeader;
import lombok.Data;

@Data
public class SalesHeaderDto {
    private SalesHeader header;
    private String xcus;
    private String customer;
//    private SalesReturnHeader returnHeader;

    // Constructor
    public SalesHeaderDto(SalesHeader header,String xcus, String supplierName) {
        this.header = header;
        this.xcus=xcus;
        this.customer = supplierName;
    }

//    public SalesHeaderDto(Returnheader header, String supplierName) {
//        this.returnHeader = header;
//        this.supplierName = supplierName;
//    }

    // Getters and setters
    public SalesHeader getHeader() {
        return header;
    }

    public void setHeader(SalesHeader header) {
        this.header = header;
    }

    public String getXcus(){
        return xcus;
    }
    public void setXcus(String xcus){
        this.xcus=xcus;
    }
    public String getCustomerName() {
        return customer;
    }

    public void setCustomerName(String customer) {
        this.customer = customer;
    }
}

