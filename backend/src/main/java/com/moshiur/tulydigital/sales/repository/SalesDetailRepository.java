package com.moshiur.tulydigital.sales.repository;

import com.moshiur.tulydigital.sales.domain.SalesDetail;
import com.moshiur.tulydigital.sales.domain.SalesDetailId;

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

    @Query("SELECT d, i FROM SalesDetail d JOIN Product i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xinvoicenumber = :invnum")
    List<Object[]> findDetailsWithInvoice(@Param("zid") int zid, @Param("invnum") String invnum);
}
