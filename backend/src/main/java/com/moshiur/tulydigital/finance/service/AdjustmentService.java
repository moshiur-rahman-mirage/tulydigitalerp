package com.moshiur.tulydigital.finance.service;

import com.moshiur.tulydigital.shared.exception.NotFoundException;
import com.moshiur.tulydigital.shared.exception.DatabaseErrors;
import com.moshiur.tulydigital.shared.exception.ReturnConfirmationException;
import org.springframework.dao.DataAccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.finance.domain.Adjustment;
import com.moshiur.tulydigital.finance.domain.AdjustmentId;
import com.moshiur.tulydigital.finance.repository.AdjustmentRepository;
import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdjustmentService extends CommonServiceImpl<Adjustment, AdjustmentId> {

    private static final Logger log = LoggerFactory.getLogger(AdjustmentService.class);

    private final AdjustmentRepository repository;

    private final ChangeLogService changeLogService;

    @PersistenceContext
    private EntityManager entityManager;

    private final JdbcTemplate jdbcTemplate;

    public AdjustmentService(AdjustmentRepository repository, ChangeLogService changeLogService, JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.changeLogService = changeLogService;
        this.jdbcTemplate = jdbcTemplate;
    }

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
            String xwh, LocalDate fromDate, LocalDate toDate,
            String xcus, String xtype, int page, int size, String sortBy,
            boolean ascending) {

        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto(" +
                "a.zid, a.xtrnnumber, a.xdate, a.xstatus, a.xwh, p.xcus, p.xorg,a.xtype, a.xlineamt) " +
                "FROM Adjustment a " +
                "LEFT JOIN Party p ON a.zid = p.zid AND a.xcus = p.xcus " +
                "WHERE a.zid = :zid AND a.xtype = :xtype");

        if (user != null && !user.isEmpty()) sql.append(" AND a.zauserid = :user");
        if (status != null && !status.isEmpty()) sql.append(" AND a.xstatus = :status");
        if (xwh != null && !xwh.isEmpty()) sql.append(" AND a.xwh = :xwh");
        if (xcus != null && !xcus.isEmpty()) sql.append(" AND a.xcus = :xcus");
        if (xtype != null && !xtype.isEmpty()) sql.append(" AND a.xtype = :xtype");
        if (fromDate != null ) sql.append(" AND a.xdate >= :fromDate");
        if (toDate != null) sql.append(" AND a.xdate <= :toDate");

        String countQueryStr = sql.toString().replaceFirst("SELECT .* FROM", "SELECT COUNT(a) FROM");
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
        if (fromDate != null ) query.setParameter("fromDate", fromDate);
        if (toDate != null ) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PayAndReceieveBalanceDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }

    public HeaderRequest confirm(int zid, String user, String xtrnnum) {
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
                throw new NotFoundException("No record found for zid: " + zid + " and xtrnnum: " + xtrnnum);
            }

            return results.get(0);
        } catch (DataAccessException e) {
            throw new ReturnConfirmationException(DatabaseErrors.userMessage(e), e);
        }
    }

    public ResponseEntity<?> createAdjustment(PayAndReceieveBalanceDto dto){
        ResponseEntity<?> validationResponse = validateAdjustmentRequest(dto);
        if (validationResponse != null) {
            return validationResponse;
        }

        // Generate a unique transaction number
        String prefix = dto.getXtype().equals("Supplier") ? "SADJ" : "CADJ";
        String generatedKey = generateTransactionNumberWithYear("adjustment", "xtrnnumber", prefix, 6, true);

        // Create and save the Adjustment
        Adjustment adjustment = createAdjustmentFromDto(dto, generatedKey);
        repository.save(adjustment);

        // Log the creation of the Adjustment
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "adjustment",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                adjustment
        );

        ApiResponse response = new ApiResponse(generatedKey, "Adjustment created successfully!");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }



    private Adjustment createAdjustmentFromDto(PayAndReceieveBalanceDto dto, String generatedKey) {
        Adjustment adjustment = new Adjustment();
        adjustment.setZid(dto.getZid());
        adjustment.setXtrnnumber(generatedKey);
        adjustment.setXcus(dto.getXcus());
        adjustment.setXwh(dto.getXwh());
        adjustment.setXadjtype(dto.getXadjtype());
        adjustment.setXlineamt(dto.getXlineamt());
        adjustment.setXdate(dto.getXdate());
        adjustment.setXstatus("Open");
        adjustment.setXstatusap("Open");
        adjustment.setXnote(dto.getXnote());
        adjustment.setXref(dto.getXref());
        adjustment.setXtype(dto.getXtype());
        return adjustment;
    }


    /**
     * Validates the Adjustment request.
     *
     * @param dto The request containing Adjustment details.
     * @return ResponseEntity with an error message if validation fails, otherwise null.
     */
    private ResponseEntity<?> validateAdjustmentRequest(PayAndReceieveBalanceDto dto) {
        if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body(new ApiResponse(dto.getXtrnnumber(), "Please enter a valid amount!"));
        }
        if (dto.getXcus() == null || dto.getXcus().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse(dto.getXtrnnumber(),"Please select a party!"));
        }
        return null;
    }

    public ResponseEntity<?> updateAdjustment(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        try {
            // Validate the request
            ResponseEntity<?> validationResponse = validateAdjustmentRequest(dto);
            if (validationResponse != null) {
                return validationResponse;
            }

            // Retrieve the existing Adjustment

            Adjustment existingAdjustment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);
            if (existingAdjustment == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(dto.getXtrnnumber(),"Transaction number: " + xtrnnumber + " Not found!"));
            }

            // Log the old data before updating
            changeLogService.logChanges(
                    "current_user", // Replace with actual user ID
                    "adjustment",
                    xtrnnumber,
                    null, // No row for header
                    existingAdjustment, // Old data
                    dto // New data
            );

            // Update the Adjustment fields
            updateAdjustmentFromDto(existingAdjustment, dto);
            repository.save(existingAdjustment);

            // Return success response
           ApiResponse response = new ApiResponse(xtrnnumber, "Adjustment updated successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to update adjustment {}", xtrnnumber, e);
            return ResponseEntity.internalServerError().body(new ApiResponse(xtrnnumber,"An error occurred while updating Adjustment."));
        }
    }

    /**
     * Updates an existing Adjustment entity from the DTO.
     *
     * @param adjustment The existing Adjustment entity.
     * @param dto        The request containing updated Adjustment details.
     */
    private void updateAdjustmentFromDto(Adjustment adjustment, PayAndReceieveBalanceDto dto) {
        adjustment.setXref(dto.getXref());
        adjustment.setXnote(dto.getXnote());
        adjustment.setXwh(dto.getXwh());
        adjustment.setXcus(dto.getXcus());
        adjustment.setXadjtype(dto.getXadjtype());
        adjustment.setXdate(dto.getXdate());
        adjustment.setXlineamt(dto.getXlineamt());
    }

    public Page<HeaderResponse> generateReport(LocalDate startDate, LocalDate endDate,
                                               String partyId, String store, String status, String type,
                                               Pageable pageable) {
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndSupplier(
                startDate, endDate, partyId, store, status,type, pageable
        );

        // Map the header results to HeaderResponse DTOs and fetch the details for each header.
        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    Adjustment header = (Adjustment) result[0];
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

    private HeaderResponse convertToHeaderResponse(Adjustment header) {
        HeaderResponse response = new HeaderResponse();
        response.setXtrnnumber(header.getXtrnnumber());
        response.setXstatus(header.getXstatus());
        if (header.getXadjtype().equals("Debit")) {
            response.setXlineamt(header.getXlineamt());
        }else{
            response.setXlineamt(header.getXlineamt().negate());
        }

        response.setXadjtype(header.getXadjtype());
        response.setXdate(header.getXdate());
        response.setXcus(header.getXcus());
        response.setXref(header.getXref());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        return response;
    }

}

