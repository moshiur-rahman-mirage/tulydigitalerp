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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReceiveHeaderId that = (ReceiveHeaderId) o;
        return zid == that.zid && Objects.equals(xgrnnum, that.xgrnnum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zid, xgrnnum);
    }
}

