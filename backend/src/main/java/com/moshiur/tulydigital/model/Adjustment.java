package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.AdjustmentId;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "adjustment", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(AdjustmentId.class)
public class Adjustment extends PaymentAndAdjustmentBase {
    @Id
    private Integer zid;

    @Id
    private String xtrnnumber;
    private String xadjtype;

}

