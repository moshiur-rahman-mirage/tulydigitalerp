package com.moshiur.tulydigital.repository;

import com.moshiur.tulydigital.id.MmappointmentId;

import com.moshiur.tulydigital.model.Mmappointment;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;


public interface MmappointmentRepository extends JpaRepository<Mmappointment, MmappointmentId> {

    public List<Mmappointment> findByZid(int zid);
    public Mmappointment findByZidAndXcase(int zid,String xcase);
}


