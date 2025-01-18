package com.moshiur.tulydigital.id;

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
