package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.HeaderXcusDto;
import com.moshiur.tulydigital.dto.PaymentAndCollectionDto;
import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.model.Party;
import com.moshiur.tulydigital.model.PaymentAndCollection;
import com.moshiur.tulydigital.repository.PaymentAndCollectionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentAndCollectionService extends CommonServiceImpl<PaymentAndCollection,PaymentAndCollectionId>{

    @Autowired
    private PaymentAndCollectionRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void deleteById(PaymentAndCollectionId id) {
        repository.deleteById(id);
    }


    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return jdbcTemplate;
    }

    @Override
    public JpaRepository<PaymentAndCollection, PaymentAndCollectionId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "paymentcollection";
    }

    @Override
    protected RowMapper<PaymentAndCollection> getRowMapper() {
        return new BeanPropertyRowMapper<>(PaymentAndCollection.class);
    }



    public Page<PaymentAndCollectionDto> getPaymentCollectionByFilter(
            int zid, String user, String status,
            String xwh, String fromDate, String toDate,
            String xcus,String xtype, int page, int size, String sortBy,
            boolean ascending) {

        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.dto.PaymentAndCollectionDto(" +
                "p.zid, p.xtrnnumber, p.xdate,p.xstatus,p.xwh, s.xcus,p.xtype, s.xorg,p.xlineamt)  " +
                "FROM PaymentAndCollection p " +
                "left JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
                "WHERE p.zid = :zid and p.xtype=:xtype");

        if (user != null && !user.isEmpty()) sql.append(" AND p.zauserid = :user");
        if (status != null && !status.isEmpty()) sql.append(" AND p.xstatus = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND p.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND p.xcus = :xcus");
        if (xtype != null && !xtype.isEmpty()) sql.append(" AND p.xtype = :xtype");
        if (fromDate != null && !fromDate.isEmpty()) sql.append(" AND p.xdate >= :fromDate");
        if (toDate != null && !toDate.isEmpty()) sql.append(" AND p.xdate <= :toDate");


        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(p) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xtype != null && !xtype.isEmpty()) countQuery.setParameter("xtype", xtype);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();




        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        }else {
            sql.append(" ORDER BY p.xtrnnumber ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<PaymentAndCollectionDto> query = entityManager.createQuery(sql.toString(), PaymentAndCollectionDto.class);
        query.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xtype != null && !xtype.isEmpty()) query.setParameter("xtype", xtype);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) query.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PaymentAndCollectionDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }
}
