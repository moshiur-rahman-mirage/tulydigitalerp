package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.dto.HeaderCusDTO;
import com.moshiur.tulydigital.id.ReturnHeaderId;
import com.moshiur.tulydigital.model.Returnheader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReturnHeaderRepository extends JpaRepository<Returnheader, ReturnHeaderId> {
    Returnheader findHeaderByZidAndXtrnxnum(int zid, String trnnum);

    @Query("SELECT new com.moshiur.tulydigital.dto.HeaderCusDTO(h, c.xorg) " +
            "FROM Returnheader h left JOIN Party c ON h.xcus = c.xcus and h.zid=c.zid " +
            "WHERE h.zid = :zid AND h.xtrnxnum = :trnnum")
    HeaderCusDTO findHeaderWithCustomerName(@Param("zid") int zid, @Param("trnnum") String trnnum);
}
