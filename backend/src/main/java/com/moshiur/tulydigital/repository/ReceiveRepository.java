package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.dto.GrnHeaderWithSupplierDto;
import com.moshiur.tulydigital.id.ReceiveHeaderId;
import com.moshiur.tulydigital.model.Receiveheader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReceiveRepository extends JpaRepository<Receiveheader, ReceiveHeaderId> {

    @Query("SELECT p FROM Receiveheader p " +
            "WHERE p.zid = :zid " +
            "AND p.xgrnnum = :xgrnnum")
    Receiveheader findHeaderByZidAndXgrnnum(int zid, String xgrnnum);


    @Query("SELECT new com.moshiur.tulydigital.dto.GrnHeaderWithSupplierDto(h, c.xorg) " +
            "FROM Receiveheader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xgrnnum = :grnNumber")
    GrnHeaderWithSupplierDto findHeaderWithCustomerName(@Param("zid") int zid, @Param("grnNumber") String grnNumber);





}

