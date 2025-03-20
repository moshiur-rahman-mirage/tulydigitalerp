package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, XusersId>, JpaSpecificationExecutor<User> {


    boolean existsByZidAndZemail(Integer zid, String zemail);

    Optional<User> findByXstaff(String xstaff);

    User findByZemail(String zemail);


    boolean existsByZidAndZemailAndXstaff(Integer zid, String zemail, String xstaff);
}
