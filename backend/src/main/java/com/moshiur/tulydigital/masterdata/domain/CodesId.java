package com.moshiur.tulydigital.masterdata.domain;


import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode
@Embeddable
public class CodesId implements Serializable {
    private int zid;
    private String xtype;
    private String xcode;

    public CodesId() {}

    public CodesId(int zid, String xtype, String xcode) {
        this.zid = zid;
        this.xtype = xtype;
        this.xcode = xcode;
    }


}

