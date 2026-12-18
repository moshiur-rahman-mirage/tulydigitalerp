package com.moshiur.tulydigital.masterdata.domain;

import com.moshiur.tulydigital.shared.domain.BaseEntity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.time.LocalDate;


@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@Table(name = "employee")
@IdClass(EmpId.class)
public class Employee extends BaseEntity {

    @Id
    @Column(name = "zid")
    private int zid;


    @Id
    @Column(name = "xstaff")
    private String xstaff;

    private String xname;
    private String xdeptname;
    private String xdesignation;
    private String xmobile;
    private String xhomephone;
    private String xmadd;
    private String xpadd;
    private String xfile;
    private Boolean is_active;
    private String xnid;

    @Column(name = "xbirthdate")
    private LocalDate xbirthdate;


}

