package com.moshiur.tulydigital.id;



import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Objects;

@Data
@Embeddable
@EqualsAndHashCode
public class StockId implements Serializable {
    private int zid;
    private String xitem;
    private String xwh;

    public StockId(){}


    public StockId(int zid, String xitem, String xwh) {
        this.zid = zid;
        this.xitem = xitem;
        this.xwh = xwh;
    }

}


