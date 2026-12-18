package com.moshiur.tulydigital.masterdata.repository;

import com.moshiur.tulydigital.masterdata.domain.Business;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Integer> {
    Business findByZid(int zid);
}

