package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.XcodesId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "xcodes")
@IdClass(XcodesId.class)
public class Xcodes extends BaseEntity {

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

    @Column(name="xgtype")
    private String xgtype;

    @Column(name="xtypeobj")
    private String xtypeobj;

    @Column(name="xmadd")
    private String xmadd;

    @Column(name = "xprofitcntr")
    private String xprofitcntr;

    public Integer getZid() {
        return zid;
    }

    public String getXtype() {
        return xtype;
    }

}

