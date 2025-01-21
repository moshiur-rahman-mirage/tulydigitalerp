package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.HeaderRequest;
import com.moshiur.tulydigital.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.id.AdjustmentId;
import com.moshiur.tulydigital.model.Adjustment;
import com.moshiur.tulydigital.repository.AdjustmentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdjustmentService extends CommonServiceImpl<Adjustment, AdjustmentId> {

    @Autowired
    private AdjustmentRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    private final JdbcTemplate jdbcTemplate;

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<Adjustment, AdjustmentId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "adjustment";
    }

    @Override
    protected RowMapper<Adjustment> getRowMapper() {
        return new BeanPropertyRowMapper<>(Adjustment.class);
    }

    public Page<PayAndReceieveBalanceDto> getAdjustmentByFilter(
            int zid, String user, String status,
            String xwh, String fromDate, String toDate,
            String xcus, String xtype, int page, int size, String sortBy,
            boolean ascending) {

        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.dto.PayAndReceieveBalanceDto(" +
                "a.zid, a.xtrnnumber, a.xdate, a.xstatus, a.xwh, p.xcus, a.xtype, p.xorg, a.xlineamt) " +
                "FROM Adjustment a " +
                "LEFT JOIN Party p ON a.zid = p.zid AND a.xcus = p.xcus " +
                "WHERE a.zid = :zid AND a.xtype = :xtype");

        if (user != null && !user.isEmpty()) sql.append(" AND a.zauserid = :user");
        if (status != null && !status.isEmpty()) sql.append(" AND a.xstatus = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND a.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND a.xcus = :xcus");
        if (xtype != null && !xtype.isEmpty()) sql.append(" AND a.xtype = :xtype");
        if (fromDate != null && !fromDate.isEmpty()) sql.append(" AND a.xdate >= :fromDate");
        if (toDate != null && !toDate.isEmpty()) sql.append(" AND a.xdate <= :toDate");

        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(a) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        countQuery.setParameter("xtype", xtype);
        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();

        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            sql.append(" ORDER BY a.xtrnnumber ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<PayAndReceieveBalanceDto> query = entityManager.createQuery(sql.toString(), PayAndReceieveBalanceDto.class);
        query.setParameter("zid", zid);
        query.setParameter("xtype", xtype);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) query.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PayAndReceieveBalanceDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }

    public HeaderRequest confirm(int zid, String user, String xtrnnum, Date date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL adjustment_confirm(?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, xtrnnum);

            // Fetch the updated record
            String fetchSql = "SELECT xtrnnumber, xstatus FROM adjustment WHERE zid = ? AND xtrnnumber = ?";
            List<HeaderRequest> results = jdbcTemplate.query(fetchSql, new Object[]{zid, xtrnnum}, (rs, rowNum) -> {
                HeaderRequest response = new HeaderRequest();
                response.setXtrnxnum(rs.getString("xtrnnumber"));
                response.setXstatus(rs.getString("xstatus"));
                return response;
            });

            if (results.isEmpty()) {
                throw new RuntimeException("No record found for zid: " + zid + " and xtrnnum: " + xtrnnum);
            }

            return results.get(0); // Return the first result
        } catch (Exception e) {
            // Log the exception for debugging
            System.err.println("Error executing procedure: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error executing procedure: " + e.getMessage(), e);
        }
    }
}