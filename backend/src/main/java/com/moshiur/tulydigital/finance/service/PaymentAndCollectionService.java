package com.moshiur.tulydigital.finance.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import com.moshiur.tulydigital.shared.exception.NotFoundException;
import com.moshiur.tulydigital.shared.exception.DatabaseErrors;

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

    private final ChangeLogService changeLogService;

    public PaymentAndCollectionService(JdbcTemplate jdbcTemplate, ChangeLogService changeLogService) {
        this.jdbcTemplate = jdbcTemplate;
        this.changeLogService = changeLogService;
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


        } catch (DataAccessException e) {
            throw new ReturnConfirmationException(DatabaseErrors.userMessage(e), e);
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
                throw new NotFoundException("No record found for zid: " + zid + " and xtrnnum: " + xtrnnum);
            }

            return results.get(0); // Return the first result
        } catch (DataAccessException ex) {
            // Business-rule failures raised by the procedure keep their message; other database errors stay internal.
            throw new ReturnConfirmationException(DatabaseErrors.userMessage(ex), ex);
        } catch (IllegalArgumentException ex) {
            throw new ReturnConfirmationException("Invalid input: " + ex.getMessage(), ex);
        }
    }

    public Page<HeaderResponse> generateReport(int zid, LocalDate startDate, LocalDate endDate,
                                               String partyId, String store, String status,String type,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndSupplier(
                zid, startDate, endDate, partyId, store, status,type, pageable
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


    // ---------------------------------------------------------------- payment / collection create / update / read / confirm

    /** Creates a supplier payment (PM--) or customer collection (COL-); returns the generated number. */
    @Transactional
    public String createPaymentOrCollection(PayAndReceieveBalanceDto dto) {
        String prefix = "";
        if (dto.getXtype().equals("Payment")) {
            prefix = "PM--";
        } else if (dto.getXtype().equals("Collection")) {
            prefix = "COL-";
        }
        requireValidAmount(dto);

        String generatedKey = generateTransactionNumberWithYear("paymentandcollection", "xtrnnumber", prefix, 6, true);

        PaymentAndCollection collection = new PaymentAndCollection();
        collection.setZid(dto.getZid());
        collection.setXtrnnumber(generatedKey);
        collection.setXcus(dto.getXcus());
        collection.setXwh(dto.getXwh());
        collection.setXlineamt(dto.getXlineamt());
        collection.setXdate(dto.getXdate());
        collection.setXstatus("Open");
        collection.setXstatusap("Open");
        collection.setXnote(dto.getXnote());
        collection.setXref(dto.getXref());
        collection.setXtype(dto.getXtype());
        repository.save(collection);
        changeLogService.logChanges("current_user", "paymentandcollection", generatedKey, null, null, collection);
        return generatedKey;
    }

    /** Updates a payment or collection, keeping its current statuses; returns its number. */
    @Transactional
    public String updatePaymentOrCollection(PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        if (xtrnnumber == null || xtrnnumber.isEmpty()) {
            throw new BusinessRuleException("Transaction number is required for update.", xtrnnumber);
        }
        PaymentAndCollection existingPayment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);
        if (existingPayment == null) {
            throw new BusinessRuleException("Transaction number: " + xtrnnumber + " Not found!", xtrnnumber);
        }
        requireValidAmount(dto);

        PaymentAndCollection updatedPayment = new PaymentAndCollection();
        updatedPayment.setZid(dto.getZid());
        updatedPayment.setXtrnnumber(dto.getXtrnnumber());
        updatedPayment.setXcus(dto.getXcus());
        updatedPayment.setXwh(dto.getXwh());
        updatedPayment.setXlineamt(dto.getXlineamt());
        updatedPayment.setXdate(dto.getXdate());
        updatedPayment.setXstatus(existingPayment.getXstatus());
        updatedPayment.setXstatusap(existingPayment.getXstatusap());
        updatedPayment.setXnote(dto.getXnote());
        updatedPayment.setXref(dto.getXref());
        updatedPayment.setXtype(dto.getXtype());

        changeLogService.logChanges("current_user", "paymentandcollection", xtrnnumber, null, existingPayment, updatedPayment);
        repository.save(updatedPayment);
        return xtrnnumber;
    }

    public HeaderResponse getPaymentOrCollection(int zid, String xtrnnumber) {
        PaymentAndCollection paymentAndCollection = repository.findByZidAndXtrnnumber(zid, xtrnnumber);
        if (paymentAndCollection == null) {
            throw new NotFoundException("No record found for zid: " + zid + " and collection: " + xtrnnumber);
        }
        HeaderResponse response = new HeaderResponse();
        response.setXinvoicenumber(paymentAndCollection.getXtrnnumber());
        response.setXref(paymentAndCollection.getXref());
        response.setXcus(paymentAndCollection.getXcus());
        response.setXlineamt(paymentAndCollection.getXlineamt());
        response.setXorg(paymentAndCollection.getXcus());
        response.setXnote(paymentAndCollection.getXnote());
        response.setXwh(paymentAndCollection.getXwh());
        response.setZid(paymentAndCollection.getZid());
        response.setXdate(paymentAndCollection.getXdate());
        return response;
    }

    /** Records the confirmation in the change log, then confirms through the {@code payment_collection_confirm} procedure. */
    public HeaderRequest confirm(ConfirmTrnDto confirmTrn) {
        changeLogService.logChanges("current_user", "paymentandcollection", confirmTrn.getXtrnxnum(), null, null, confirmTrn);
        return confirm(confirmTrn.getZid(), confirmTrn.getZemail(), confirmTrn.getXtrnxnum(),
                confirmTrn.getXdate(), confirmTrn.getXwh(), confirmTrn.getLen());
    }

    private static void requireValidAmount(PayAndReceieveBalanceDto dto) {
        if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Please enter a valid amount!", dto.getXtrnnumber());
        }
    }
}
