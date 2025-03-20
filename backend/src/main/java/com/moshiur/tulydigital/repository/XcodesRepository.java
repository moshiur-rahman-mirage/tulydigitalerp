package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.model.Codes;
import com.moshiur.tulydigital.id.XcodesId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface XcodesRepository extends JpaRepository<Codes, XcodesId> , JpaSpecificationExecutor<Codes> {

    @Query("SELECT e FROM Codes e WHERE e.zid = :zid and e.xtype=:xtype and e.xcode LIKE %:searchText% OR e.xlong LIKE %:searchText%")
    List<Codes> findBySearchTextAndZid(@Param("zid") int zid, @Param("xtype") String xtype, @Param("searchText") String searchText);

    @Query("SELECT e FROM Codes e WHERE e.zactive='1' and e.zid = :zid and e.xtype=:xtype and e.xcode LIKE %:searchText% OR e.xlong LIKE %:searchText%")
    List<Codes> findActiveXcodesByZidAndType(@Param("zid") int zid, @Param("xtype") String xtype);

    boolean existsByZidAndXtypeAndXcode(int zid, String xtype,String xcode);

    List<Codes> findByXtype(@Param("xtype") String xtype);


}

