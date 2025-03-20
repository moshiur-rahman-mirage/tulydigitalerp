package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PartyId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "party")
@IdClass(PartyId.class)
public class Party extends BaseEntity {

    @Id
    @Column(name = "zid")
    private int zid;

    @Id
    @Column(name = "xcus")
    private String xcus;

    private String xorg;
    private String xgtype;
    private String xtype;
    private String xmadd;
    private String xphone;
    private String xemail;
    private String xcontact;
    private String xcontactmobile;
}
