package com.moshiur.tulydigital.masterdata.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDTO {
    private Integer zid;
    private String xitem;
    private String xdesc;
    private String xunit;
    private String xunitpur;
    private BigDecimal xcfpur;
    private String xgitem;
    private String xcatitem;

    public ProductDTO() {

    }

    public ProductDTO(Integer zid, String xitem, String xdesc, String xunit, String xunitpur, BigDecimal xcfpur, String xgitem, String xcatitem) {
        this.zid = zid;
        this.xitem = xitem;
        this.xdesc = xdesc;
        this.xunit = xunit;
        this.xunitpur = xunitpur;
        this.xcfpur = xcfpur;
        this.xgitem = xgitem;
        this.xcatitem = xcatitem;
    }
}
