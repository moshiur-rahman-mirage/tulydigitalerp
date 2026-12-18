package com.moshiur.tulydigital.finance.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "paymentandcollection", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(PaymentAndCollectionId.class)
public class PaymentAndCollection extends PaymentAndAdjustmentBase {
    @Id
    private Integer zid;

    @Id
    private String xtrnnumber;

}
