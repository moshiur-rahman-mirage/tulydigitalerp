package com.moshiur.tulydigital.repository;




import com.moshiur.tulydigital.id.PdmstId;
import com.moshiur.tulydigital.model.Pdmst;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PdmstRepository extends JpaRepository<Pdmst, PdmstId>, JpaSpecificationExecutor<Pdmst> {

    @Query("SELECT e FROM Pdmst e WHERE e.zid = :zid and  e.xstaff LIKE %:searchText% OR e.xname LIKE %:searchText% OR" +
            " e.xmobile LIKE %:searchText% OR e.xjobtitle LIKE %:searchText%")
    List<Pdmst> findBySearchTextAndZid(@Param("zid") String zid, @Param("searchText") String searchText);

    boolean existsByZidAndXstaffAndXposition(Integer zid, String xstaff, String xposition);

    boolean existsByZidAndXposition(int zid,String xposition);


    boolean existsByZidAndXmobile(Integer zid, String xmobile);

    List <Pdmst> findByZidAndZactive(int zid,String zactive);

    Pdmst findByZidAndXposition(int zid, String xposition);


}
