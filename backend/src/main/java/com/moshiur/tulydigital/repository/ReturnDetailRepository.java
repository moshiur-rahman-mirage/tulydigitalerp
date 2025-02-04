package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.ReturnDetailId;
import com.moshiur.tulydigital.model.Receivedetail;
import com.moshiur.tulydigital.model.ReturnDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnDetailRepository extends JpaRepository<ReturnDetail, ReturnDetailId> {
    List<ReturnDetail> findByZidAndXtrnxnum(int zid, String grnNumber);

    @Query("SELECT d, i FROM ReturnDetail d JOIN Product i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xtrnxnum = :xtrnxnum")
    List<Object[]> findDetailsWithItem(@Param("zid") int zid, @Param("xtrnxnum") String xtrnxnum);


    @Query("SELECT d, p.xdesc,p.xunitpur FROM ReturnDetail d join Product p on d.zid=p.zid and d.xitem=p.xitem " +
            "WHERE d.xtrnxnum = :xtrnxnum AND d.zid = :zid")
    List<Object[]> findDetailsByHeader(
            @Param("xtrnxnum") String xtrnxnum,
            @Param("zid") int zid
    );

}
