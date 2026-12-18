package com.moshiur.tulydigital.inventory.repository;

import com.moshiur.tulydigital.inventory.domain.PogrndetailId;
import com.moshiur.tulydigital.inventory.domain.Receivedetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceiveDetailRepository extends JpaRepository<Receivedetail, PogrndetailId> {


    List<Receivedetail> findByZidAndXgrnnum(int zid, String xgrnnum);

    @Query("SELECT d, p.xdesc,p.xunitpur FROM Receivedetail d join Product p on d.zid=p.zid and d.xitem=p.xitem " +
            "WHERE d.xgrnnum = :xgrnnum AND d.zid = :zid")
    List<Object[]> findDetailsByHeader(
            @Param("xgrnnum") String xgrnnum,
            @Param("zid") int zid
    );

    @Query("SELECT d, i FROM Receivedetail d JOIN Product i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xgrnnum = :xgrnnum")
    List<Object[]> findDetailsWithItem(@Param("zid") int zid, @Param("xgrnnum") String xgrnnum);
}
