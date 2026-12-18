package com.moshiur.tulydigital.masterdata.repository;

import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.domain.ProductId;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, ProductId> {

    @Query("SELECT e FROM Product e WHERE e.zid = :zid and (e.xdesc LIKE %:searchText% or e.xgenericdesc like %:searchText% or e.xgenericname like %:searchText% or e.xitem like %:searchText%)")
    List<Product> findBySearchTextAndZid(@Param("zid") int zid, @Param("searchText") String searchText);



    Page<Product> findByZid(int zid, Pageable pageable);

    List<Product> findAllByZid(int zid);
    Product findByZidAndXitem(int zid, String xitem);

    boolean existsByZidAndXitem(Integer zid, String xitem);

    void deleteByXitem(String xitem);






    boolean existsByXdescAndZidAndXitemNot(String xdesc, Integer zid, String xitem);

    Product findByXitem(String xitem);

    boolean existsByXdesc(String xdesc);
}

