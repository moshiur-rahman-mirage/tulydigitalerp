package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.GrnRequest;
import com.moshiur.tulydigital.repository.ReceiveRepository;
import com.moshiur.tulydigital.dto.PogrnheaderXcusdto;
import com.moshiur.tulydigital.id.ReceiveHeaderId;
import com.moshiur.tulydigital.model.Receiveheader;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.*;


@Service
    public class ReceiveService extends CommonServiceImpl<Receiveheader, ReceiveHeaderId>{

        @Autowired
        private ReceiveRepository repository;

        private final JdbcTemplate jdbcTemplate;
        private SimpleJdbcCall simpleJdbcCall;


        @PersistenceContext
        private EntityManager entityManager;

        private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;


        private final PrimaryKeyService primaryKeyService;

    public ReceiveService(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate, PrimaryKeyService primaryKeyService, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.primaryKeyService = primaryKeyService;
        this.simpleJdbcCall = new SimpleJdbcCall(dataSource)
                .withProcedureName("receive_confirm")
                .declareParameters(
                        new SqlParameter("v_zid", Types.INTEGER),
                        new SqlParameter("v_user", Types.VARCHAR),
                        new SqlParameter("v_grnnum", Types.VARCHAR),
                        new SqlParameter("v_date", Types.DATE),
                        new SqlParameter("v_wh", Types.VARCHAR),
                        new SqlParameter("v_trnlength", Types.INTEGER)
                );
    }




        public Receiveheader createGrn(Receiveheader receiveheader) {
//            String generatedKey=primaryKeyService.getGeneratedPrimaryKey(receiveheader.getZid(),"GRN Number","GRN-",6);
            String generatedKey=generateTransactionNumber("receiveheader","xgrnnum","GRN-",6);
            receiveheader.setXgrnnum(generatedKey);
            receiveheader.setZauserid(SecurityContextHolder.getContext().getAuthentication().getName());
            receiveheader.setZtime(LocalDateTime.now());
            receiveheader.setXstatus("Open");
            receiveheader.setXpreparer(receiveheader.getZauserid());
            receiveheader.setXstatusdoc("Open");
            receiveheader.setXstatusgrn("Open");
            return repository.save(receiveheader);
        }





    public GrnRequest confirmGRN(int zid, String user, String grnnum, Date date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL receive_confirm(?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, grnnum, date, wh, trnlength);

            // Fetch the updated GRN details
            String fetchSql = "SELECT xgrnnum, xstatusgrn FROM pogrnheader WHERE zid = ? AND xgrnnum = ?";
            return jdbcTemplate.queryForObject(fetchSql, new Object[]{zid, grnnum}, (rs, rowNum) -> {
                GrnRequest response = new GrnRequest();
                response.setXgrnnum(rs.getString("xgrnnum"));
                response.setXstatusgrn(rs.getString("xstatusgrn"));
                return response;
            });

        } catch (Exception e) {
            // Log the exception for debugging
            System.err.println("Error executing procedure: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error executing procedure: " + e.getMessage(), e);
        }
    }



    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<Receiveheader, ReceiveHeaderId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "Receiveheader";
    }

    @Override
    protected RowMapper<Receiveheader> getRowMapper() {
        return new BeanPropertyRowMapper<>(Receiveheader.class);
    }




    public Page<PogrnheaderXcusdto> getAllFilteredGrn(
            int zid, String user, String superior, String status,
            String xwh, String fromDate, String toDate, String xcus,
            int page, int size, String sortBy, boolean ascending) {

        // Build the base SQL query
        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.dto.PogrnheaderXcusdto(" +
                "p.zid, p.xgrnnum, p.xdate, s.xcus, s.xorg, p.xwh, x.xlong, p.xstatusgrn, " +
                "p.zauserid, p.zauserid) " +
                "FROM Receiveheader p " +
                "left JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
                "left JOIN Xcodes x ON p.zid = x.zid AND p.xwh = x.xcode AND x.xtype = 'Branch' " +
                "WHERE p.zid = :zid");

        // Add conditions dynamically based on parameters
        if (user != null && !user.isEmpty()) sql.append(" AND p.zauserid = :user");
        if (superior != null && !superior.isEmpty()) sql.append(" AND p.xsuperiorsp = :superior");
        if (status != null && !status.isEmpty()) sql.append(" AND p.xstatusgrn = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND p.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND p.xcus = :xcus");
        if (fromDate != null && !fromDate.isEmpty()) sql.append(" AND p.xdate >= :fromDate");
        if (toDate != null && !toDate.isEmpty()) sql.append(" AND p.xdate <= :toDate");


        // Count query for total records
        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(p) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (superior != null && !superior.isEmpty()) countQuery.setParameter("superior", superior);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();




        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        }else {
            sql.append(" ORDER BY p.xgrnnum ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<PogrnheaderXcusdto> query = entityManager.createQuery(sql.toString(), PogrnheaderXcusdto.class);
        query.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (superior != null && !superior.isEmpty()) query.setParameter("superior", superior);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null && !fromDate.isEmpty()) query.setParameter("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty()) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PogrnheaderXcusdto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }




}