package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.dto.HeaderCusDTO;
import com.moshiur.tulydigital.dto.SalesHeaderDto;
import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesRepository extends JpaRepository<SalesHeader, SalesHeaderId> {

    @Query("SELECT p FROM SalesHeader p " +
            "WHERE p.zid = :zid " +
            "AND p.xinvoicenumber = :xinvoicenumber")
    SalesHeader findByZidAndXinvoicenumber(int zid, String xinvoicenumber);


    @Query("SELECT new com.moshiur.tulydigital.dto.SalesHeaderDto(h,c.xcus, c.xorg) " +
            "FROM SalesHeader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xinvoicenumber = :invnum")
    SalesHeaderDto findHeaderWithCustomerName(@Param("zid") int zid, @Param("invnum") String invnum);


}
