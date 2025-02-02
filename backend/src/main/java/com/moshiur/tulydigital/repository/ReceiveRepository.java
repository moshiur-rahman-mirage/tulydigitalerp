package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.dto.HeaderCusDTO;
import com.moshiur.tulydigital.id.ReceiveHeaderId;
import com.moshiur.tulydigital.model.Receiveheader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import java.util.List;

public interface ReceiveRepository extends JpaRepository<Receiveheader, ReceiveHeaderId> {

    @Query("SELECT p FROM Receiveheader p " +
            "WHERE p.zid = :zid " +
            "AND p.xgrnnum = :xgrnnum")
    Receiveheader findHeaderByZidAndXgrnnum(int zid, String xgrnnum);


    @Query("SELECT new com.moshiur.tulydigital.dto.HeaderCusDTO(h, c.xorg) " +
            "FROM Receiveheader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xgrnnum = :grnNumber")
    HeaderCusDTO findHeaderWithCustomerName(@Param("zid") int zid, @Param("grnNumber") String grnNumber);


    @Query("SELECT h, p.xorg, p.xmadd FROM Receiveheader h " +
            "JOIN Party p ON h.zid=p.zid and h.xcus = p.xcus " +
            "WHERE h.xdate BETWEEN :startDate AND :endDate " +
            "AND (:supplierId IS NULL or :supplierId = '' OR h.xcus = :supplierId) " +
            "AND (:store IS NULL or :store = '' OR h.xwh = :store) " +
            "AND (:status IS NULL OR :status='' or h.xstatusgrn = :status)")
    List<Object[]> findHeadersByDateAndSupplier2(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("supplierId") String supplierId,
            @Param("store") String store,
            @Param("status") String status
    );

    @Query("SELECT h, p.xorg, p.xmadd FROM Receiveheader h " +
            "JOIN Party p ON h.zid=p.zid and h.xcus = p.xcus " +
            "WHERE h.xdate BETWEEN :startDate AND :endDate " +
            "AND (:supplierId IS NULL or :supplierId = '' OR h.xcus = :supplierId) " +
            "AND (:store IS NULL or :store = '' OR h.xwh = :store) " +
            "AND (:status IS NULL OR :status='' or h.xstatusgrn = :status)")
    Page<Object[]> findHeadersByDateAndSupplier(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("supplierId") String supplierId,
            @Param("store") String store,
            @Param("status") String status,
            Pageable pageable
    );





}

