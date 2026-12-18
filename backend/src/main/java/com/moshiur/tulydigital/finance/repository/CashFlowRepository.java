package com.moshiur.tulydigital.finance.repository;

import com.moshiur.tulydigital.finance.domain.CashFlow;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface CashFlowRepository extends JpaRepository<CashFlow, CashFlow.CashFlowId> {

    @Query("SELECT h, p.xorg, p.xmadd FROM CashFlow h " +
            "JOIN Party p ON h.zid=p.zid and h.xcus = p.xcus " +
            "WHERE h.zid = :zid AND h.xdate BETWEEN :startDate AND :endDate " +
            "AND (:partyId IS NULL or :partyId = '' OR h.xcus = :partyId) " +
            "AND (:store IS NULL or :store = '' OR h.xwh = :store) " +
            "AND (h.xtype = :type) ")

    Page<Object[]> findHeadersByDateAndParty(
            @Param("zid") int zid,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("partyId") String partyId,
            @Param("store") String store,
            @Param("type") String type,
            Pageable pageable
    );
}
