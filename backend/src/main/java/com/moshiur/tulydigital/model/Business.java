package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "zbusiness")
@Data
public class Business extends BaseEntity {

    @Id
    @Column(name = "zid", insertable = false, updatable = false)
    private Integer zid;
    private String xmadd;
    private String xtin;
    private String xbin;
    private String xname;
    @Lob
    private byte[] ximage;


}
