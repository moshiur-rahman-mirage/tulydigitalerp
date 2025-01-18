package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.model.PaymentAndCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentAndCollectionRepository extends JpaRepository<PaymentAndCollection, PaymentAndCollectionId> {
    PaymentAndCollection findByZidAndXtrnnumber(Integer zid, String xtrnnumber);
}
