package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PaymentAndCollectionId;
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
