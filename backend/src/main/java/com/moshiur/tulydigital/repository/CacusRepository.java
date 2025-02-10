package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.PartyId;
import com.moshiur.tulydigital.model.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CacusRepository extends JpaRepository<Party, PartyId> {

    public Party findByZidAndXcus(int zid, String xcus);


    boolean existsByXorgAndXtypeAndZidAndXcusNot(String xorg,String xtype, Integer zid, String xcus);

    boolean existsByZidAndXcus(Integer zid, String xcus);
}
