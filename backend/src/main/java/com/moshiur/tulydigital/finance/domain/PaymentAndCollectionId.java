package com.moshiur.tulydigital.finance.domain;

import lombok.*;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@EqualsAndHashCode
public class PaymentAndCollectionId implements Serializable {
    private Integer zid;
    private String xtrnnumber;
}
