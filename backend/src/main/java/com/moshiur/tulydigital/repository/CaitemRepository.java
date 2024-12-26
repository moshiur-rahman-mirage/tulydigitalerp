package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.CaitemId;
import com.moshiur.tulydigital.model.Caitem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaitemRepository extends JpaRepository<Caitem, CaitemId> {

    @Query("SELECT e FROM Caitem e WHERE e.zid = :zid and e.xdesc LIKE %:searchText% or e.xgenericdesc like %:searchText% or e.xgenericname like %:searchText% or e.xitem like %:searchText% ")
    List<Caitem> findBySearchTextAndZid(@Param("zid") int zid, @Param("searchText") String searchText);



    Page<Caitem> findByZid(int zid, Pageable pageable);
    Caitem findByZidAndXitem(int zid,String xitem);



    @Query("SELECT d, i FROM Pogrndetail d JOIN Caitem i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xgrnnum = :xgrnnum")
    List<Object[]> findDetailsWithItem(@Param("zid") int zid, @Param("xgrnnum") String xgrnnum);

    boolean existsByXdescAndZidAndXitemNot(String xdesc, Integer zid, String xitem);
}

