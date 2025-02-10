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
    private String xmadd;
    private String xphone;
//    private SalesReturnHeader returnHeader;

    // Constructor
    public SalesHeaderDto(SalesHeader header,String xcus, String supplierName,String xmadd,String xphone) {
        this.header = header;
        this.xcus=xcus;
        this.customer = supplierName;
        this.xmadd=xmadd;
        this.xphone=xphone;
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

