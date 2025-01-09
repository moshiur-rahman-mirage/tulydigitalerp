package com.moshiur.tulydigital.model;


import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table
@IdClass(XusersId.class)
public class Xusers extends BaseEntity {

    @Id
    @Column(name = "zid", insertable = true, updatable = false)
    private int zid;



    @Id
    @Column(name = "zemail")
    private String zemail;

    @Column(name = "xpassword")
    private String xpassword;


    
    @Column(name="xstaff")
    private String xstaff;


    @Column(name = "zactive")
    private String zactive;

    private String  xrole;

    @Column(name="xwh")
    private String xwh;


    public Integer getZid() {
        return zid;
    }
    public void setZid(Integer zid) {
        this.zid = zid;
    }

    public String getZemail() {
        return zemail;
    }

    }
