package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.SalesDetailId;
import com.moshiur.tulydigital.model.Receivedetail;
import com.moshiur.tulydigital.model.SalesDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesDetailRepository extends JpaRepository<SalesDetail, SalesDetailId> {

    List<SalesDetail> findByZidAndXinvoicenumber(int zid, String xinvoicenumber);

}
