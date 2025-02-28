package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService extends CommonServiceImpl<Product, ProductId> {
    private final ProductRepository productRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    @PersistenceContext
    private EntityManager entityManager;


    @Autowired
    public ProductService(ProductRepository productRepository,
                          NamedParameterJdbcTemplate jdbcTemplate) {
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
    }






    public List<Product> searchByText(int zid, String searchText) {
        return productRepository.findBySearchTextAndZid(zid,searchText);
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {

        return jdbcTemplate;
    }

    @Override
    public JpaRepository<Product, ProductId> getRepository() {
        return productRepository;
    }

    @Override
    protected String getTableName() {
        return "product"; // Replace with your actual table name if necessary.
    }

    @Override
    protected RowMapper<Product> getRowMapper() {
        return new BeanPropertyRowMapper<>(Product.class);
    }


    public Page<ProductDTO> getAllFilteredItem(
            int zid,
            String gitem, String catitem, String item,
            int page, int size, String sortBy, boolean ascending) {

        StringBuilder sql = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.dto.ProductDTO(" +
                        "p.zid, p.xitem, p.xdesc, p.xunit,p.xunit,p.xcfpur, p.xgitem, p.xcatitem) " + // Added closing parenthesis
                        "FROM Product p " +
                        "WHERE p.zid = :zid"
        );


        // Add conditions dynamically based on parameters
        if (gitem != null && !gitem.isEmpty()) sql.append(" AND p.xgitem = :gitem");
        if (catitem != null && !catitem.isEmpty()) sql.append(" AND p.xcatitem = :catitem");
        if (item != null && !item.isEmpty()) sql.append(" AND p.xitem = :item");


        // Count query for total records
        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(p) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        if (gitem != null && !gitem.isEmpty()) countQuery.setParameter("gitem", gitem);
        if (catitem != null && !catitem.isEmpty()) countQuery.setParameter("catitem", catitem);
        if (item != null && !item.isEmpty()) countQuery.setParameter("item", item);

        long totalRecords = countQuery.getSingleResult();




        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        }else {
            sql.append(" ORDER BY p.xitem ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<ProductDTO> query = entityManager.createQuery(sql.toString(), ProductDTO.class);
        query.setParameter("zid", zid);
        if (gitem != null && !gitem.isEmpty()) query.setParameter("gitem", gitem);
        if (catitem != null && !catitem.isEmpty()) query.setParameter("catitem", catitem);
        if (item != null && !item.isEmpty()) query.setParameter("item", item);


        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<ProductDTO> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }


    @Cacheable(value = "items", key = "'allitems'")
    public List<Product> getAllItems() {
        return productRepository.findAll();
    }



}
