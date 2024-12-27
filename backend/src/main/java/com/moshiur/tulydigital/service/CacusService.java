package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.PartyDTO;
import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.id.CacusId;
import com.moshiur.tulydigital.model.Cacus;
import com.moshiur.tulydigital.repository.CacusRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.http.Part;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CacusService extends CommonServiceImpl<Cacus, CacusId> {

    private final CacusRepository cacusRepository;
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    public CacusService(NamedParameterJdbcTemplate jdbcTemplate, CacusRepository cacusRepository) {
        super(jdbcTemplate);
        this.cacusRepository = cacusRepository;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<Cacus, CacusId> getRepository() {
        return cacusRepository;
    }

    @Override
    protected String getTableName() {
        return "Cacus";
    }

    @Override
    protected RowMapper<Cacus> getRowMapper() {

        return new BeanPropertyRowMapper<>(Cacus.class);
    }

    @Override
    public Cacus save(Cacus entity) {
        return cacusRepository.save(entity);
    }


    public Page<PartyDTO> getAllFilteredCus(
            int zid, String type, String cus,
            int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.dto.PartyDTO(" +
                        "zid, xcus, xorg, xmadd, xmobile, xphone, xtype, xgtype, xemail, xcontact, xcontactmobile) " +
                        "FROM Cacus WHERE zid = :zid"
        );

        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(1) FROM Cacus WHERE zid = :zid"
        );

        // Dynamic conditions
        if (type != null && !type.isEmpty()) {
            baseQuery.append(" AND xtype = :type");
            countQuery.append(" AND xtype = :type");
        }
        if (cus != null && !cus.isEmpty()) {
            baseQuery.append(" AND xcus = :cus");
            countQuery.append(" AND xcus = :cus");
        }

        // Sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            baseQuery.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            baseQuery.append(" ORDER BY xcus ASC"); // Default sorting
        }

        // Count query
        TypedQuery<Long> countTypedQuery = entityManager.createQuery(countQuery.toString(), Long.class);
        countTypedQuery.setParameter("zid", zid);
        if (type != null && !type.isEmpty()) countTypedQuery.setParameter("type", type);
        if (cus != null && !cus.isEmpty()) countTypedQuery.setParameter("cus", cus);

        long totalRecords = countTypedQuery.getSingleResult();

        // Data query with pagination
        TypedQuery<PartyDTO> dataQuery = entityManager.createQuery(baseQuery.toString(), PartyDTO.class);
        dataQuery.setParameter("zid", zid);
        if (type != null && !type.isEmpty()) dataQuery.setParameter("type", type);
        if (cus != null && !cus.isEmpty()) dataQuery.setParameter("cus", cus);

        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<PartyDTO> results = dataQuery.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }





}
