package com.moshiur.tulydigital.model;


import com.moshiur.tulydigital.id.XtrnId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "xtrn", schema = "dbo")
@Data
@IdClass(XtrnId.class)
public class Xtrn extends BaseEntity {
    @Id
    private int zid;

    @Id
    private String xtypetrn;

    @Id
    private String xtrn;


    private String xaction;
    private String xdesc;
    private Integer xnum;
    private Integer xinc;
    private String xwh;
    private String zactive;
    private String xacc;


}

