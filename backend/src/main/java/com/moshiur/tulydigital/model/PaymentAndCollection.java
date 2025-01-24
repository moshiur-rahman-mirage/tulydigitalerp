package com.moshiur.tulydigital.model;

import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;
import java.util.Date;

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
