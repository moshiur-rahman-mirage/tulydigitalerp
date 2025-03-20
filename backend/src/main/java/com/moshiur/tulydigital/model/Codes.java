package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.XcodesId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "xcodes")
@IdClass(XcodesId.class)
public class Codes extends BaseEntity {

    @Id
    @Column(name = "zid")
    private int zid;

    @Id
    @Column(name = "xtype")
    private String xtype;

    @Id
    @Column(name = "xcode")
    private String xcode;


    @Column(name = "xlong")
//    @NotBlank(message = "'Description' field is required.")
    private String xlong;

    @Column(name = "zactive")
    private String zactive;

    @Column(name="xemail")
    private String xemail;


    @Column(name="xphone")
    private String xphone;



    public Integer getZid() {
        return zid;
    }

    public String getXtype() {
        return xtype;
    }

}

