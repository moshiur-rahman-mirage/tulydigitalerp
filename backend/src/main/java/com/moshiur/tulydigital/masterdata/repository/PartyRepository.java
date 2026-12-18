package com.moshiur.tulydigital.masterdata.repository;

import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.domain.PartyId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartyRepository extends JpaRepository<Party, PartyId> {

    Party findByZidAndXcus(int zid, String xcus);


    boolean existsByXorgAndXtypeAndZidAndXcusNot(String xorg,String xtype, Integer zid, String xcus);

    boolean existsByZidAndXcus(Integer zid, String xcus);

    List<Party> findByZidAndXtype(Integer zid, String xtype);
}
