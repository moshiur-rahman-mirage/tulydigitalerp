package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.PartyId;
import com.moshiur.tulydigital.model.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartyRepository extends JpaRepository<Party, PartyId> {

    public Party findByZidAndXcus(int zid, String xcus);


    boolean existsByXorgAndXtypeAndZidAndXcusNot(String xorg,String xtype, Integer zid, String xcus);

    boolean existsByZidAndXcus(Integer zid, String xcus);

    public List<Party> findByXtype(String xtype);
}
