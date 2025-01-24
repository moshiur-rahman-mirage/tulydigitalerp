package com.moshiur.tulydigital.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDateTime;
import java.util.Date;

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
    private Boolean is_active;
    private String xnid;

    @Column(name = "xbirthdate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date xbirthdate;


}

