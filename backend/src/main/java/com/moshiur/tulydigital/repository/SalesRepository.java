package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.dto.HeaderCusDTO;
import com.moshiur.tulydigital.dto.SalesHeaderDto;
import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface SalesRepository extends JpaRepository<SalesHeader, SalesHeaderId> {

    @Query("SELECT p FROM SalesHeader p " +
            "WHERE p.zid = :zid " +
            "AND p.xinvoicenumber = :xinvoicenumber")
    SalesHeader findByZidAndXinvoicenumber(int zid, String xinvoicenumber);


    @Query("SELECT new com.moshiur.tulydigital.dto.SalesHeaderDto(h,c.xcus, c.xorg,c.xmadd,c.xphone) " +
            "FROM SalesHeader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xinvoicenumber = :invnum")
    SalesHeaderDto findHeaderWithCustomerName(@Param("zid") int zid, @Param("invnum") String invnum);


    @Query("SELECT h, p.xorg, p.xmadd FROM SalesHeader h " +
            "JOIN Party p ON h.zid=p.zid and h.xcus = p.xcus " +
            "WHERE h.xdate BETWEEN :startDate AND :endDate " +
            "AND (:supplierId IS NULL or :supplierId = '' OR h.xcus = :supplierId) " +
            "AND (:store IS NULL or :store = '' OR h.xwh = :store) " +
            "AND (h.xtype = :type) " +
            "AND (:status IS NULL OR :status='' or h.xstatussales = :status)")
    Page<Object[]> findHeadersByDateAndSupplier(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("supplierId") String supplierId,
            @Param("store") String store,
            @Param("type") String type,
            @Param("status") String status,
            Pageable pageable
    );


}
