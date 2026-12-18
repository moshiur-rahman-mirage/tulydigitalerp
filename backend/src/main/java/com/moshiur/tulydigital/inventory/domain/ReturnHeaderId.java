package com.moshiur.tulydigital.inventory.domain;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
@Embeddable

public class ReturnHeaderId implements Serializable {

    private Integer zid;
    private String xtrnxnum;

    public ReturnHeaderId() {}


    public ReturnHeaderId(Integer zid, String xtrnxnum) {
        this.zid = zid;
        this.xtrnxnum = xtrnxnum;
    }

    public Integer getZid() {
        return zid;
    }

    public void setZid(Integer zid) {
        this.zid = zid;
    }

    public String getXtrnxnum() {
        return xtrnxnum;
    }

    public void setXtrnxnum(String xtrnxnum) {
        this.xtrnxnum = xtrnxnum;
    }

    // Override equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReturnHeaderId that = (ReturnHeaderId) o;
        return Objects.equals(zid, that.zid) && Objects.equals(xtrnxnum, that.xtrnxnum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zid, xtrnxnum);
    }
}
