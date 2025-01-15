package com.moshiur.tulydigital.id;



import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@EqualsAndHashCode
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class XtrnId implements Serializable {
    private int zid;
    private String xtypetrn;
    private String xtrn;


}

