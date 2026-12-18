package com.moshiur.tulydigital.inventory.domain;


import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
@Embeddable

public class ReturnDetailId implements Serializable {

    private Integer zid;
    private String xtrnxnum;
    private Integer xrow;

    // Default constructor
    public ReturnDetailId() {}

    // Parameterized constructor
    public ReturnDetailId(Integer zid, String xtrnxnum, Integer xrow) {
        this.zid = zid;
        this.xtrnxnum = xtrnxnum;
        this.xrow = xrow;
    }

    // Getters and Setters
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

    public Integer getXrow() {
        return xrow;
    }

    public void setXrow(Integer xrow) {
        this.xrow = xrow;
    }

    // Override equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReturnDetailId that = (ReturnDetailId) o;
        return Objects.equals(zid, that.zid) &&
                Objects.equals(xtrnxnum, that.xtrnxnum) &&
                Objects.equals(xrow, that.xrow);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zid, xtrnxnum, xrow);
    }
}