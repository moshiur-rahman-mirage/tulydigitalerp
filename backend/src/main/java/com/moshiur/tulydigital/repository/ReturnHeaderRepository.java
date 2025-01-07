package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.ReturnHeaderId;
import com.moshiur.tulydigital.model.ReturnHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReturnHeaderRepository extends JpaRepository<ReturnHeader, ReturnHeaderId> {
}
