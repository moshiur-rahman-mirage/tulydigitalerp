package com.moshiur.tulydigital.finance.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


@EqualsAndHashCode(callSuper = true)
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

