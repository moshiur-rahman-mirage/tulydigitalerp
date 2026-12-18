package com.moshiur.tulydigital.finance.service;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.finance.domain.PaymentAndCollection;
import com.moshiur.tulydigital.finance.domain.PaymentAndCollectionId;
import com.moshiur.tulydigital.finance.repository.PaymentAndCollectionRepository;
import com.moshiur.tulydigital.shared.exception.ReturnConfirmationException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentAndCollectionService extends CommonServiceImpl<PaymentAndCollection,PaymentAndCollectionId>{

    @Autowired
    private PaymentAndCollectionRepository repository;

    @PersistenceContext
    private EntityManager entityManager;



    private final JdbcTemplate jdbcTemplate;

    public PaymentAndCollectionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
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



    public Page<PayAndReceieveBalanceDto> getPaymentCollectionByFilter(
            int zid, String user, String status,
            String xwh, LocalDate fromDate, LocalDate toDate,
            String xcus,String xtype, int page, int size, String sortBy,
            boolean ascending) {

        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto(" +
                "p.zid, p.xtrnnumber, p.xdate,p.xstatus,p.xwh, s.xcus,s.xorg,p.xtype, p.xlineamt)  " +
                "FROM PaymentAndCollection p " +
                "left JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
                "WHERE p.zid = :zid and p.xtype=:xtype");

        if (user != null && !user.isEmpty()) sql.append(" AND p.zauserid = :user");
        if (status != null && !status.isEmpty()) sql.append(" AND p.xstatus = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND p.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND p.xcus = :xcus");
        if (xtype != null && !xtype.isEmpty()) sql.append(" AND p.xtype = :xtype");
        if (fromDate != null) sql.append(" AND p.xdate >= :fromDate");
        if (toDate != null) sql.append(" AND p.xdate <= :toDate");


        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(p) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xtype != null && !xtype.isEmpty()) countQuery.setParameter("xtype", xtype);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null ) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null ) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();




        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        }else {
            sql.append(" ORDER BY p.xtrnnumber ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<PayAndReceieveBalanceDto> query = entityManager.createQuery(sql.toString(), PayAndReceieveBalanceDto.class);
        query.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xtype != null && !xtype.isEmpty()) query.setParameter("xtype", xtype);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null ) query.setParameter("fromDate", fromDate);
        if (toDate != null) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PayAndReceieveBalanceDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }


    public HeaderRequest confirm_old(int zid, String user, String xtrnnum, LocalDate date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL payment_collection_confirm(?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, xtrnnum);

            String fetchSql = "SELECT xtrnnumber, xstatus FROM paymentandcollection WHERE zid = ? AND xtrnnumber = ?";
            return jdbcTemplate.queryForObject(fetchSql, new Object[]{zid, xtrnnum}, (rs, rowNum) -> {
                HeaderRequest response = new HeaderRequest();
                response.setXtrnxnum(rs.getString("xtrnnumber"));
                response.setXstatus(rs.getString("xstatus"));
                return response;
            });


        } catch (Exception e) {
            // Log the exception for debugging
            System.err.println("Error executing procedure: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error executing procedure: " + e.getMessage(), e);
        }
    }

    public HeaderRequest confirm(int zid, String user, String xtrnnum, LocalDate date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL payment_collection_confirm(?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, xtrnnum);

            // Fetch the updated record
            String fetchSql = "SELECT xtrnnumber, xstatus FROM paymentandcollection WHERE zid = ? AND xtrnnumber = ?";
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
        } catch (DataAccessException ex) {
            // Handle database exceptions
            Throwable root = ex.getRootCause();
            String pgMessage = root != null ? root.getMessage() : ex.getMessage();
            String cleanMessage;
            if (pgMessage != null && pgMessage.contains("ERROR:")) {
                cleanMessage = pgMessage.substring(pgMessage.indexOf("ERROR:") + 6).trim();
                cleanMessage = cleanMessage.split("\n")[0]; // remove extra lines
            } else {
                cleanMessage = pgMessage;
            }
            throw new ReturnConfirmationException("Database error: " + cleanMessage, ex);

        } catch (IllegalArgumentException ex) {
            // Handle invalid parameters
            throw new ReturnConfirmationException("Invalid input: " + ex.getMessage(), ex);

        } catch (Exception ex) {
            // Catch-all for unexpected exceptions
            throw new ReturnConfirmationException("Unexpected error: " + ex.getMessage(), ex);
        }
    }

    public Page<HeaderResponse> generateReport(LocalDate startDate, LocalDate endDate,
                                               String partyId, String store, String status,String type,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndSupplier(
                startDate, endDate, partyId, store, status,type, pageable
        );

        // Map the header results to HeaderResponse DTOs and fetch the details for each header.
        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    PaymentAndCollection header = (PaymentAndCollection) result[0];
                    String supplierName = (String) result[1];
                    String supplierAddress = (String) result[2];

                    HeaderResponse response = convertToHeaderResponse(header);
                    response.setXcusdesc(supplierName);
                    response.setXmadd(supplierAddress);


                    return response;
                })
                .collect(Collectors.toList());

        // Return a Page of HeaderResponse objects.
        return new PageImpl<>(headerResponses, pageable, headersWithSupplier.getTotalElements());
    }

    private HeaderResponse convertToHeaderResponse(PaymentAndCollection header) {
        HeaderResponse response = new HeaderResponse();
        response.setXtrnnumber(header.getXtrnnumber());
        response.setXstatus(header.getXstatus());
        response.setXlineamt(header.getXlineamt());
        response.setXdate(header.getXdate());
        response.setXcus(header.getXcus());
        response.setXref(header.getXref());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        return response;
    }

}
