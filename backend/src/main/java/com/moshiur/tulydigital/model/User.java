package com.moshiur.tulydigital.model;


import com.moshiur.tulydigital.id.UsersId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name="users")
@IdClass(UsersId.class)
public class User extends BaseEntity {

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

    private Long roleid;

    @Column(name="xwh")
    private String xwh;

    @Column(name="xfile")
    private String xfile;



    }
