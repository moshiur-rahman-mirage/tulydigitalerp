package com.moshiur.tulydigital.masterdata.domain;

import com.moshiur.tulydigital.shared.domain.BaseEntity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "business")
@Data

public class Business extends BaseEntity {

    @Id
    @Column(name = "zid", insertable = false, updatable = false)
    private Integer zid;
    private String xmadd;
    private String xtin;
    private String xbin;
    private String xname;
    private String ximage;
    private String xphone;
    private String xcontactphone;


    public Business(){

    }

    public Business(Business other) {
        this.xname = other.xname;
        this.xmadd = other.xmadd;
        this.xtin = other.xtin;
        this.xbin = other.xbin;
        this.ximage = other.ximage;
        this.xphone=other.xphone;
        this.xcontactphone=other.xcontactphone;
    }


}
