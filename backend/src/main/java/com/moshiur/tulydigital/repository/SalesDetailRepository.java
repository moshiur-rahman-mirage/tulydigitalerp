package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.SalesDetailId;
import com.moshiur.tulydigital.model.SalesDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesDetailRepository extends JpaRepository<SalesDetail, SalesDetailId> {
}
