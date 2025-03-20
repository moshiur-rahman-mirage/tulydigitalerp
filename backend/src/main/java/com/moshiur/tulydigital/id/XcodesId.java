package com.moshiur.tulydigital.id;


import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Objects;

@EqualsAndHashCode
@Embeddable
public class XcodesId implements Serializable {
    private int zid;
    private String xtype;
    private String xcode;

    public XcodesId() {}

    public XcodesId(int zid, String xtype, String xcode) {
        this.zid = zid;
        this.xtype = xtype;
        this.xcode = xcode;
    }


}

