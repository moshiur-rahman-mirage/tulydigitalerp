package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.dto.GrnHeaderWithSupplierDto;
import com.moshiur.tulydigital.dto.PogrnheaderXcusdto;
import com.moshiur.tulydigital.id.PogrnHeaderId;
import com.moshiur.tulydigital.model.Pogrnheader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface PogrnHeaderRepository extends JpaRepository<Pogrnheader, PogrnHeaderId> {

    Optional<Pogrnheader> findByZidAndXgrnnum(int zid, String xgrnnum);


    @Query("SELECT p FROM Pogrnheader p " +
            "WHERE p.zid = :zid " +
            "AND p.xgrnnum = :xgrnnum")
    Pogrnheader findHeaderByZidAndXgrnnum(int zid, String xgrnnum);




    void deleteByZidAndXgrnnum(int zid, String xgrnnum);


    @Query("SELECT new com.moshiur.tulydigital.dto.GrnHeaderWithSupplierDto(h, c.xorg) " +
            "FROM Pogrnheader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xgrnnum = :grnNumber")
    GrnHeaderWithSupplierDto findHeaderWithCustomerName(@Param("zid") int zid, @Param("grnNumber") String grnNumber);





    @Query("SELECT new com.moshiur.tulydigital.dto.PogrnheaderXcusdto(" +
            "p.zid, p.xgrnnum, p.xdate, s.xcus, s.xorg, p.xwh, x.xlong, p.xstatus, p.xstatusgrn, p.zauserid,pd.xname) " +
            "FROM Pogrnheader p " +
            "JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
            "JOIN Employee pd ON p.zid = pd.zid AND p.xpreparer = pd.xstaff " +
            "JOIN Xcodes x ON p.zid = x.zid AND p.xwh = x.xcode and x.xtype='Branch' " +
            "WHERE p.zid=:zid and p.xgrnnum  like %:searchText% or s.xorg like %:searchText%")
    List<PogrnheaderXcusdto> findGrnWithZidAndSearchText(@Param("zid") int zid, @Param("searchText") String searchText);

    @Procedure(procedureName = "zabsp_PO_confirmGRN")
    void confirmGRN(int zid, String user, String xgrnnum, Date xdate, String xwh, int len);
}

