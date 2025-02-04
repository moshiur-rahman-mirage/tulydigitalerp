package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.SalesDetailId;
import com.moshiur.tulydigital.model.Receivedetail;
import com.moshiur.tulydigital.model.SalesDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesDetailRepository extends JpaRepository<SalesDetail, SalesDetailId> {

    List<SalesDetail> findByZidAndXinvoicenumber(int zid, String xinvoicenumber);

    @Query("SELECT d, p.xdesc,p.xunitpur FROM SalesDetail d join Product p on d.zid=p.zid and d.xitem=p.xitem " +
            "WHERE d.xinvoicenumber = :xinvoicenumber AND d.zid = :zid")
    List<Object[]> findDetailsByHeader(
            @Param("xinvoicenumber") String xinvoicenumber,
            @Param("zid") int zid
    );

}
