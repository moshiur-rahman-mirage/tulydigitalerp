package com.moshiur.tulydigital.sales.service;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.shared.dto.DetailResponse;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.shared.exception.ReturnConfirmationException;
import com.moshiur.tulydigital.sales.domain.SalesDetail;
import com.moshiur.tulydigital.sales.repository.SalesDetailRepository;
import com.moshiur.tulydigital.sales.domain.SalesHeader;
import com.moshiur.tulydigital.sales.domain.SalesHeaderId;
import com.moshiur.tulydigital.sales.repository.SalesRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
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
public class SalesService extends CommonServiceImpl<SalesHeader, SalesHeaderId> {

    private final SalesRepository headerRepository;


    private final SalesDetailRepository detailRepository;

    public SalesService(SalesRepository headerRepository, SalesDetailRepository detailRepository, JdbcTemplate jdbcTemplate) {
        this.headerRepository = headerRepository;
        this.detailRepository = detailRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }
    @PersistenceContext
    private EntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;
    @Override
    public JpaRepository<SalesHeader, SalesHeaderId> getRepository() {
        return headerRepository;
    }

    @Override
    protected String getTableName() {
        return "salesheader";
    }

    @Override
    protected RowMapper<SalesHeader> getRowMapper() {
        return new BeanPropertyRowMapper<>(SalesHeader.class);
    }

    public Page<HeaderXcusDto> getSalesByFilter(
            int zid, String user, String status,
            String xwh, LocalDate fromDate, LocalDate toDate, String xcus,String xtype,
            int page, int size, String sortBy, boolean ascending) {

        // Build the base SQL query for sales
        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.shared.dto.HeaderXcusDto(" +
                "s.zid, s.xinvoicenumber, s.xdate, p.xcus, p.xorg, s.xwh,  s.xstatussales,s.xnote,s.xref, " +
                "s.zauserid) " +
                "FROM SalesHeader s " +
                "LEFT JOIN Party p ON s.zid = p.zid AND s.xcus = p.xcus " +
                "WHERE s.zid = :zid and s.xtype=:xtype ");

        // Add conditions dynamically based on parameters
        if (user != null && !user.isEmpty()) sql.append(" AND s.zauserid = :user");
        if (status != null && !status.isEmpty()) sql.append(" AND s.xstatussales = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND s.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND s.xcus = :xcus");
        if (fromDate != null ) sql.append(" AND s.xdate >= :fromDate");
        if (toDate != null ) sql.append(" AND s.xdate <= :toDate");

        // Count query for total records
        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(s) FROM");
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryStr, Long.class);
        countQuery.setParameter("zid", zid);
        countQuery.setParameter("xtype", xtype);

        if (user != null && !user.isEmpty()) countQuery.setParameter("user", user);
        if (status != null && !status.isEmpty()) countQuery.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) countQuery.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) countQuery.setParameter("xcus", xcus);
        if (fromDate != null ) countQuery.setParameter("fromDate", fromDate);
        if (toDate != null ) countQuery.setParameter("toDate", toDate);

        long totalRecords = countQuery.getSingleResult();

        // Add sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            sql.append(" ORDER BY s.xinvoicenumber ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<HeaderXcusDto> query = entityManager.createQuery(sql.toString(), HeaderXcusDto.class);
        query.setParameter("zid", zid);
        query.setParameter("xtype", xtype);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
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

    public HeaderRequest confirm(int zid, String user, String invnum, LocalDate date, String wh, int trnlength) {
        try {
            // Execute the stored procedure
            String callSql = "CALL sales_confirm(?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, invnum, date, wh, trnlength);

            // Fetch the updated GRN details
            String fetchSql = "SELECT xinvoicenumber, xstatussales FROM salesheader WHERE zid = ? AND xinvoicenumber = ?";
            return jdbcTemplate.queryForObject(fetchSql, new Object[]{zid, invnum}, (rs, rowNum) -> {
                HeaderRequest response = new HeaderRequest();
                response.setXinvoicenumber(rs.getString("xinvoicenumber"));
                response.setXstatussales(rs.getString("xstatussales"));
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


    public Page<HeaderResponse> generateReport(LocalDate startDate, LocalDate endDate,
                                               String supplierId, String store,String type, String status,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = headerRepository.findHeadersByDateAndSupplier(
                startDate, endDate, supplierId, store, type, status, pageable
        );

        // Map the header results to HeaderResponse DTOs and fetch the details for each header.
        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    SalesHeader header = (SalesHeader) result[0];
                    String supplierName = (String) result[1];
                    String supplierAddress = (String) result[2];

                    HeaderResponse response = convertToHeaderResponse(header);
                    response.setXcusdesc(supplierName);
                    response.setXmadd(supplierAddress);

                    // Fetch the details for this header. If you need to support pagination here, you'll
                    // need a similar approach on the detailRepository.
                    List<Object[]> details = detailRepository.findDetailsByHeader(
                            header.getXinvoicenumber(), header.getZid()
                    );
                    response.setDetails(convertToDetailResponses(details));
                    return response;
                })
                .collect(Collectors.toList());

        // Return a Page of HeaderResponse objects.
        return new PageImpl<>(headerResponses, pageable, headersWithSupplier.getTotalElements());
    }

    private HeaderResponse convertToHeaderResponse(SalesHeader header) {
        HeaderResponse response = new HeaderResponse();
        response.setXinvoicenumber(header.getXinvoicenumber());
        response.setXstatus(header.getXstatussales());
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
                    SalesDetail detail = (SalesDetail) result[0];
                    String xdesc = (String) result[1]; // Product description
                    String xunitpur = (String) result[2];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(xdesc);
                    detailResponse.setXqtygrn(detail.getXqty());
                    detailResponse.setXunitpur(xunitpur);
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());
    }



}
