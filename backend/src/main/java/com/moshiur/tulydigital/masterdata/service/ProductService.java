package com.moshiur.tulydigital.masterdata.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.dto.ProductDTO;
import com.moshiur.tulydigital.masterdata.domain.ProductId;
import com.moshiur.tulydigital.masterdata.repository.ProductRepository;
import com.moshiur.tulydigital.shared.security.CurrentUser;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService extends CommonServiceImpl<Product, ProductId> {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    @PersistenceContext
    private EntityManager entityManager;

    private final ChangeLogService changeLogService;



    public ProductService(ProductRepository productRepository,
                          NamedParameterJdbcTemplate jdbcTemplate, ChangeLogService changeLogService) {
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.changeLogService = changeLogService;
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


    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'view')")
    public Page<ProductDTO> getAllFilteredItem(
            int zid,
            String gitem, String catitem, String item,
            int page, int size, String sortBy, boolean ascending) {

        StringBuilder sql = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.masterdata.dto.ProductDTO(" +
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

    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'add')")
    @CacheEvict(value = "items", allEntries = true)
    public ResponseEntity<ApiResponse> createProduct(ProductDTO products) {
        String generatedKey="";
        try {
            boolean isXdescUsed = productRepository.existsByXdesc(products.getXdesc());
            if (isXdescUsed) {
                throw new IllegalArgumentException("The provided product name is already present.");
            }
            generatedKey = generateTransactionNumber("product", "xitem", "1", 4);

            // Create and save the Product
            Product item = new Product();
            item.setZid(products.getZid());
            item.setXitem(generatedKey);
            item.setXdesc(products.getXdesc());
            item.setXunit(products.getXunit());
            item.setXunitpur(products.getXunitpur());
            item.setXgitem(products.getXgitem());
            item.setXcatitem(products.getXcatitem());
            item.setXcfpur(products.getXcfpur());

            productRepository.save(item);

            // Log the creation of the Product
            changeLogService.logChanges(
                    CurrentUser.username(),
                    "product",
                    generatedKey,
                    null,
                    null,
                    item
            );

            return ResponseEntity.ok(new ApiResponse(generatedKey,"Product Created Successfully"));
        } catch (IllegalArgumentException ex) {
            // Return error in 'data.message' format
            return ResponseEntity.badRequest().body(new ApiResponse(generatedKey,ex.getMessage()));
        } catch (Exception ex) {
            log.error("Failed to create product {}", products.getXdesc(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("","An error occurred while creating the product."));
        }
    }

    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'update')")
    @CacheEvict(value = "items", allEntries = true)
    public ResponseEntity<ApiResponse> updateItem(ProductDTO productDTO) {
        try {
            String xitem = productDTO.getXitem();
            String xdesc = productDTO.getXdesc();

            // Validate the request
            if (xitem == null || xitem.isEmpty()) {
                throw new IllegalArgumentException("Product Code is required for update.");
            }
            if (xdesc == null || xdesc.isEmpty()) {
                throw new IllegalArgumentException("Description (xdesc) is required.");
            }

            // Fetch the existing Product
            Product existsItem = productRepository.findByZidAndXitem(productDTO.getZid(), productDTO.getXitem());
            if (existsItem == null) {
                throw new IllegalArgumentException("Item not found.");
            }

            // Check if the new description is already in use by another Product
            boolean isXdescUsed = productRepository.existsByXdescAndZidAndXitemNot(xdesc, productDTO.getZid(), productDTO.getXitem());
            if (isXdescUsed) {
                throw new IllegalArgumentException("The provided name is already in use by another item.");
            }

            // Log the old data before updating
            changeLogService.logChanges(
                    CurrentUser.username(), // Replace with actual user ID
                    "product",
                    xitem,
                    null, // No row for header
                    existsItem, // Old data
                    productDTO // New data
            );

            // Update Product fields
            existsItem.setXdesc(productDTO.getXdesc());
            existsItem.setXgitem(productDTO.getXgitem());
            existsItem.setXcatitem(productDTO.getXcatitem());
            existsItem.setXunitpur(productDTO.getXunitpur());
            existsItem.setXunit(productDTO.getXunit());
            existsItem.setXcfpur(productDTO.getXcfpur());

            // Save the updated Product
            productRepository.save(existsItem);

            // Return success message
            return ResponseEntity.ok(new ApiResponse(productDTO.getXitem(),"Product Updated Successfully"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(productDTO.getXitem(),ex.getMessage()));
        } catch (Exception ex) {
            log.error("Failed to update product {}", productDTO.getXitem(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(productDTO.getXitem(),"An error occurred while updating Product."));
        }
    }

    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'delete')")
    public ResponseEntity<String> deleteProduct( String xitem) {
        try {
            // Validate input
            if ( xitem == null || xitem.isEmpty()) {
                throw new IllegalArgumentException(" Product Code required.");
            }

            Product existsItem = productRepository.findByXitem(xitem);
            if (existsItem == null) {
                return ResponseEntity.badRequest().body("Product not found.");
            }

            // Log the deletion
            changeLogService.logChanges(
                    CurrentUser.username(),
                    "product",
                    xitem,
                    null,
                    existsItem, // Old data before deletion
                    null // New data is null since we're deleting
            );

            // Delete the product
            productRepository.deleteByXitem(xitem);

            return ResponseEntity.ok("Product deleted successfully.");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            log.error("Failed to delete product {}", xitem, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while deleting the product.");
        }
    }
}
