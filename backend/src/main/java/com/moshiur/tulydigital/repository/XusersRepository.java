package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.Xusers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface XusersRepository extends JpaRepository<Xusers, XusersId>, JpaSpecificationExecutor<Xusers> {


    boolean existsByZidAndZemail(Integer zid, String zemail);

    public Optional<Xusers> findByXstaff(String xstaff);

    Xusers findByZemail(String zemail);


    boolean existsByZidAndZemailAndXstaff(Integer zid, String zemail, String xstaff);
}
