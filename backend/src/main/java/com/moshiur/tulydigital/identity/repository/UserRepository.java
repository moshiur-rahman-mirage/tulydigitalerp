package com.moshiur.tulydigital.identity.repository;

import com.moshiur.tulydigital.identity.domain.User;
import com.moshiur.tulydigital.identity.domain.UsersId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, UsersId>, JpaSpecificationExecutor<User> {


    boolean existsByZidAndZemail(Integer zid, String zemail);

    Optional<User> findByXstaff(String xstaff);

    User findByZemailAndZactive(String zemail,String zactive);


    boolean existsByZidAndZemailAndXstaff(Integer zid, String zemail, String xstaff);

    boolean existsByZemail(String zemail);
}
