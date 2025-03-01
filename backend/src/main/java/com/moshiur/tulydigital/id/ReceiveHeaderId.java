package com.moshiur.tulydigital.id;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@EqualsAndHashCode
public class ReceiveHeaderId implements Serializable {

    private int zid;
    private String xgrnnum;

    public ReceiveHeaderId() {
    }

    public ReceiveHeaderId(int zid, String xgrnnum) {
        this.zid = zid;
        this.xgrnnum = xgrnnum;
    }

    public int getZid() {
        return zid;
    }

    public void setZid(int zid) {
        this.zid = zid;
    }

    public String getXgrnnum() {
        return xgrnnum;
    }

    public void setXgrnnum(String xgrnnum) {
        this.xgrnnum = xgrnnum;
    }


}

