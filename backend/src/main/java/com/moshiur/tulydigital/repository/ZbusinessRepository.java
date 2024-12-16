package com.moshiur.tulydigital.repository;



import com.moshiur.tulydigital.model.Zbusiness;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ZbusinessRepository extends JpaRepository<Zbusiness, Integer> {
    Zbusiness findByZid(int zid);
}

