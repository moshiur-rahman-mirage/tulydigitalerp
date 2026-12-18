package com.moshiur.tulydigital.masterdata.domain;



import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
@Embeddable
public class EmpId implements Serializable {
    private int zid;
    private String xstaff;


    public EmpId() {}

    public EmpId(int zid, String xstaff) {
        this.zid = zid;
        this.xstaff = xstaff;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpId empId = (EmpId) o;
        return zid == empId.zid && Objects.equals(xstaff, empId.xstaff) && Objects.equals(empId, empId.xstaff);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zid, xstaff);
    }
}



