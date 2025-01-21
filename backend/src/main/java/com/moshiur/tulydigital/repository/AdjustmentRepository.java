package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.model.Adjustment;
import com.moshiur.tulydigital.id.AdjustmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdjustmentRepository extends JpaRepository<Adjustment, AdjustmentId> {
    Adjustment findByZidAndXtrnnumber(Integer zid, String xtrnnumber);
}
