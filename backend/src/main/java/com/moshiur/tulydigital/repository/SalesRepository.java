package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesRepository extends JpaRepository<SalesHeader, SalesHeaderId> {

    @Query("SELECT p FROM SalesHeader p " +
            "WHERE p.zid = :zid " +
            "AND p.xinvoicenumber = :xinvoicenumber")
    SalesHeader findByZidAndXinvoicenumber(int zid, String xinvoicenumber);


}
