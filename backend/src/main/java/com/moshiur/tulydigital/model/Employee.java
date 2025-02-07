package com.moshiur.tulydigital.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDate;
import java.time.LocalDateTime;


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

