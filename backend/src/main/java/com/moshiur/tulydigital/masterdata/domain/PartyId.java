package com.moshiur.tulydigital.masterdata.domain;


import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

@Data
@Embeddable
public class PartyId implements Serializable {
    private int zid;
    private String xcus;

    public PartyId(){}

    public PartyId(int zid, String xcus) {
        this.zid = zid;
        this.xcus = xcus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartyId partyId = (PartyId) o;
        return Objects.equals(zid, partyId.zid) && Objects.equals(xcus, partyId.xcus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zid, xcus);
    }
}

