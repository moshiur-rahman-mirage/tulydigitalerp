package com.moshiur.tulydigital.sales.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SalesDetailId implements Serializable {

    private Integer zid;
    private String xinvoicenumber;
    private Integer xrow;

    public SalesDetailId() {
    }

    // Parameterized constructor
    public SalesDetailId(Integer zid, String xinvoicenumber, Integer xrow) {
        this.zid = zid;
        this.xinvoicenumber = xinvoicenumber;
        this.xrow = xrow;
    }

    // Getters and Setters
    public Integer getZid() {
        return zid;
    }

    public void setZid(Integer zid) {
        this.zid = zid;
    }

    public String getXinvoicenumber() {
        return xinvoicenumber;
    }

    public void setXinvoicenumber(String xinvoicenumber) {
        this.xinvoicenumber = xinvoicenumber;
    }

    public Integer getXrow() {
        return xrow;
    }

    public void setXrow(Integer xrow) {
        this.xrow = xrow;
    }

    // equals() method
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SalesDetailId that = (SalesDetailId) o;
        return Objects.equals(zid, that.zid) &&
                Objects.equals(xinvoicenumber, that.xinvoicenumber) &&
                Objects.equals(xrow, that.xrow);
    }

    // hashCode() method
    @Override
    public int hashCode() {
        return Objects.hash(zid, xinvoicenumber, xrow);
    }

    // toString() method (optional, for debugging)
    @Override
    public String toString() {
        return "SalesDetailId{" +
                "zid=" + zid +
                ", xinvoicenumber='" + xinvoicenumber + '\'' +
                ", xrow=" + xrow +
                '}';
    }
}
