package com.moshiur.tulydigital.repository;


import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, ProductId> {

    @Query("SELECT e FROM Product e WHERE e.zid = :zid and e.xdesc LIKE %:searchText% or e.xgenericdesc like %:searchText% or e.xgenericname like %:searchText% or e.xitem like %:searchText% ")
    List<Product> findBySearchTextAndZid(@Param("zid") int zid, @Param("searchText") String searchText);



    Page<Product> findByZid(int zid, Pageable pageable);
    Product findByZidAndXitem(int zid, String xitem);

    boolean existsByZidAndXitem(Integer zid, String xitem);

    void deleteByXitem(String xitem);


    @Query("SELECT d, i FROM Receivedetail d JOIN Product i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xgrnnum = :xgrnnum")
    List<Object[]> findDetailsWithItem(@Param("zid") int zid, @Param("xgrnnum") String xgrnnum);


    @Query("SELECT d, i FROM SalesDetail d JOIN Product i ON d.xitem = i.xitem and d.zid=i.zid " +
            "WHERE d.zid = :zid AND d.xinvoicenumber = :invnum")
    List<Object[]> findDetailsWithInvoice(@Param("zid") int zid, @Param("invnum") String invnum);




    boolean existsByXdescAndZidAndXitemNot(String xdesc, Integer zid, String xitem);

    Product findByXitem(String xitem);

    boolean existsByXdesc(String xdesc);
}

