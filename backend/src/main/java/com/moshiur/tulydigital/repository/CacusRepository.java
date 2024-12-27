package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.CacusId;
import com.moshiur.tulydigital.model.Cacus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CacusRepository extends JpaRepository<Cacus, CacusId> {
    @Query("SELECT c FROM Cacus c WHERE c.zid = :zid AND c.xtype = :xtype")
    List<Cacus> findByZidAndXtype(@Param("zid") int zid, @Param("xtype") String xtype);

    @Query("SELECT e FROM Cacus e WHERE e.zid = :zid and e.xorg LIKE %:searchText% OR e.xcus LIKE %:searchText% or e.xmadd like %:searchText% ")
    List<Cacus> findBySearchTextAndZid(@Param("zid") int zid, @Param("searchText") String searchText);

    public Cacus findByZidAndXcus(int zid,String xcus);


    boolean existsByXorgAndZidAndXcusNot(String xorg, Integer zid, String xcus);
}
