package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;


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
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService extends CommonServiceImpl<Product, ProductId> {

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


    /** The business's products (cached per business). */
    @Cacheable(value = "items", key = "#zid")
    public List<Product> getAllItems(int zid) {
        return productRepository.findAllByZid(zid);
    }

    /** Creates a product with a generated item code; the name must be unique. Returns the item code. */
    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'add')")
    @CacheEvict(value = "items", allEntries = true)
    @Transactional
    public String createProduct(ProductDTO products) {
        if (productRepository.existsByXdesc(products.getXdesc())) {
            throw new BusinessRuleException("The provided product name is already present.");
        }
        String generatedKey = generateTransactionNumber("product", "xitem", "1", 4);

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
        changeLogService.logChanges(CurrentUser.username(), "product", generatedKey, null, null, item);
        return generatedKey;
    }

    /** Updates a product; its name must not be used by another product. Returns the item code. */
    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'update')")
    @CacheEvict(value = "items", allEntries = true)
    @Transactional
    public String updateItem(ProductDTO productDTO) {
        String xitem = productDTO.getXitem();
        String xdesc = productDTO.getXdesc();
        if (xitem == null || xitem.isEmpty()) {
            throw new BusinessRuleException("Product Code is required for update.", xitem);
        }
        if (xdesc == null || xdesc.isEmpty()) {
            throw new BusinessRuleException("Description (xdesc) is required.", xitem);
        }
        Product existsItem = productRepository.findByZidAndXitem(productDTO.getZid(), xitem);
        if (existsItem == null) {
            throw new BusinessRuleException("Item not found.", xitem);
        }
        if (productRepository.existsByXdescAndZidAndXitemNot(xdesc, productDTO.getZid(), xitem)) {
            throw new BusinessRuleException("The provided name is already in use by another item.", xitem);
        }

        changeLogService.logChanges(CurrentUser.username(), "product", xitem, null, existsItem, productDTO);
        existsItem.setXdesc(productDTO.getXdesc());
        existsItem.setXgitem(productDTO.getXgitem());
        existsItem.setXcatitem(productDTO.getXcatitem());
        existsItem.setXunitpur(productDTO.getXunitpur());
        existsItem.setXunit(productDTO.getXunit());
        existsItem.setXcfpur(productDTO.getXcfpur());
        productRepository.save(existsItem);
        return xitem;
    }

    /** Deletes a product by item code. */
    @PreAuthorize("@authorizationService.hasPermission(authentication, 'PRODUCTS', 'delete')")
    @Transactional
    public void deleteProduct(String xitem) {
        if (xitem == null || xitem.isEmpty()) {
            throw new BusinessRuleException(" Product Code required.");
        }
        Product existsItem = productRepository.findByXitem(xitem);
        if (existsItem == null) {
            throw new BusinessRuleException("Product not found.");
        }
        changeLogService.logChanges(CurrentUser.username(), "product", xitem, null, existsItem, null);
        productRepository.deleteByXitem(xitem);
    }

    public Optional<Product> findProduct(Integer zid, String xitem) {
        return Optional.ofNullable(productRepository.findByZidAndXitem(zid, xitem));
    }
}
