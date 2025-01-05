package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.dto.PogrndetailXitemdto;
import com.moshiur.tulydigital.id.PogrndetailId;
import com.moshiur.tulydigital.model.Receivedetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiveDetailRepository extends JpaRepository<Receivedetail, PogrndetailId> {


    List<Receivedetail> findByZidAndXgrnnum(int zid, String xgrnnum);


}
