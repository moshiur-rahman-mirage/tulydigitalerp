package com.moshiur.tulydigital.inventory.service;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.shared.dto.DetailResponse;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.inventory.repository.ReceiveDetailRepository;
import com.moshiur.tulydigital.inventory.domain.ReceiveHeaderId;
import com.moshiur.tulydigital.inventory.repository.ReceiveRepository;
import com.moshiur.tulydigital.inventory.domain.Receivedetail;
import com.moshiur.tulydigital.inventory.domain.Receiveheader;
import com.moshiur.tulydigital.shared.exception.ReturnConfirmationException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Service
    public class ReceiveService extends CommonServiceImpl<Receiveheader, ReceiveHeaderId>{

        @Autowired
        private ReceiveRepository repository;

        @Autowired
        private ReceiveDetailRepository detailRepository;

        private final JdbcTemplate jdbcTemplate;
        private final SimpleJdbcCall simpleJdbcCall;


        @PersistenceContext
        private EntityManager entityManager;

        private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;




    public ReceiveService(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate,  DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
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



    public HeaderRequest confirmGRN(int zid, String user, String grnnum, LocalDate date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL receive_confirm(?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, grnnum, date, wh, trnlength);

            // Fetch the updated GRN details
            String fetchSql = "SELECT xgrnnum, xstatusgrn FROM receiveheader WHERE zid = ? AND xgrnnum = ?";
            return jdbcTemplate.queryForObject(fetchSql, new Object[]{zid, grnnum}, (rs, rowNum) -> {
                HeaderRequest response = new HeaderRequest();
                response.setXgrnnum(rs.getString("xgrnnum"));
                response.setXstatusgrn(rs.getString("xstatusgrn"));
                return response;
            });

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




    public Page<HeaderXcusDto> getGrnByFilter(
            int zid, String user, String superior, String status,
            String xwh, LocalDate fromDate, LocalDate toDate, String xcus,
            int page, int size, String sortBy, boolean ascending) {

        // Build the base SQL query
        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.shared.dto.HeaderXcusDto(" +
                "p.zid, p.xgrnnum, p.xdate, s.xcus, s.xorg, p.xwh, p.xstatusgrn, " +
                "p.zauserid) " +
                "FROM Receiveheader p " +
                "left JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
                "WHERE p.zid = :zid");

        // Add conditions dynamically based on parameters
        if (user != null && !user.isEmpty()) sql.append(" AND p.zauserid = :user");
        if (superior != null && !superior.isEmpty()) sql.append(" AND p.xsuperiorsp = :superior");
        if (status != null && !status.isEmpty()) sql.append(" AND p.xstatusgrn = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND p.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND p.xcus = :xcus");
        if (fromDate != null ) sql.append(" AND p.xdate >= :fromDate");
        if (toDate != null ) sql.append(" AND p.xdate <= :toDate");


        // Count query for total records
        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(p) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (superior != null && !superior.isEmpty()) countQuery.setParameter("superior", superior);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null ) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null ) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();




        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        }else {
            sql.append(" ORDER BY p.xgrnnum ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<HeaderXcusDto> query = entityManager.createQuery(sql.toString(), HeaderXcusDto.class);
        query.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (superior != null && !superior.isEmpty()) query.setParameter("superior", superior);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null ) query.setParameter("fromDate", fromDate);
        if (toDate != null ) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<HeaderXcusDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }







    private HeaderResponse convertToHeaderResponse2(Receiveheader header) {
        HeaderResponse response = new HeaderResponse();
        response.setXgrnnum(header.getXgrnnum());
        response.setXstatusgrn(header.getXstatusgrn());
        response.setXdate(header.getXdate());
        response.setXcus(header.getXcus());
        response.setXref(header.getXref());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        return response;
    }

    private List<DetailResponse> convertToDetailResponses2(List<Object[]> detailsWithDesc) {
        return detailsWithDesc.stream()
                .map(result -> {
                    Receivedetail detail = (Receivedetail) result[0];
                    String xdesc = (String) result[1]; // Product description
                    String xunitpur = (String) result[2];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(xdesc); // Set product description
                    detailResponse.setXqtygrn(detail.getXqtygrn());
                    detailResponse.setXunitpur(xunitpur);
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());
    }







    public Page<HeaderResponse> generateReport(LocalDate startDate, LocalDate endDate,
                                               String supplierId, String store, String status,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndSupplier(
                startDate, endDate, supplierId, store, status, pageable
        );

        // Map the header results to HeaderResponse DTOs and fetch the details for each header.
        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    Receiveheader header = (Receiveheader) result[0];
                    String supplierName = (String) result[1];
                    String supplierAddress = (String) result[2];

                    HeaderResponse response = convertToHeaderResponse(header);
                    response.setXcusdesc(supplierName);
                    response.setXmadd(supplierAddress);

                    // Fetch the details for this header. If you need to support pagination here, you'll
                    // need a similar approach on the detailRepository.
                    List<Object[]> details = detailRepository.findDetailsByHeader(
                            header.getXgrnnum(), header.getZid()
                    );
                    response.setDetails(convertToDetailResponses(details));
                    return response;
                })
                .collect(Collectors.toList());

        // Return a Page of HeaderResponse objects.
        return new PageImpl<>(headerResponses, pageable, headersWithSupplier.getTotalElements());
    }

    private HeaderResponse convertToHeaderResponse(Receiveheader header) {
        HeaderResponse response = new HeaderResponse();
        response.setXgrnnum(header.getXgrnnum());
        response.setXstatusgrn(header.getXstatusgrn());
        response.setXdate(header.getXdate());
        response.setXcus(header.getXcus());
        response.setXref(header.getXref());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        return response;
    }

    private List<DetailResponse> convertToDetailResponses(List<Object[]> detailsWithDesc) {
        return detailsWithDesc.stream()
                .map(result -> {
                    Receivedetail detail = (Receivedetail) result[0];
                    String xdesc = (String) result[1]; // Product description
                    String xunitpur = (String) result[2];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(xdesc);
                    detailResponse.setXqtygrn(detail.getXqtygrn());
                    detailResponse.setXunitpur(xunitpur);
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());
    }




}