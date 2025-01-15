package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesRepository extends JpaRepository<SalesHeader, SalesHeaderId> {
}
