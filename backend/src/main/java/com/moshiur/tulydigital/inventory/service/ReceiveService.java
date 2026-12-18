package com.moshiur.tulydigital.inventory.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.masterdata.MasterDataLookup;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.shared.security.CurrentUser;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.dto.DetailItemRequest;
import com.moshiur.tulydigital.inventory.dto.HeaderCusDTO;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import com.moshiur.tulydigital.shared.exception.DatabaseErrors;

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

        private final ChangeLogService changeLogService;

        private final MasterDataLookup masterData;

    public ReceiveService(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource,
                          ChangeLogService changeLogService, MasterDataLookup masterData) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.changeLogService = changeLogService;
        this.masterData = masterData;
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
            // Business-rule failures raised by the procedure keep their message; other database errors stay internal.
            throw new ReturnConfirmationException(DatabaseErrors.userMessage(ex), ex);
        } catch (IllegalArgumentException ex) {
            throw new ReturnConfirmationException("Invalid input: " + ex.getMessage(), ex);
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







    public Page<HeaderResponse> generateReport(int zid, LocalDate startDate, LocalDate endDate,
                                               String supplierId, String store, String status,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndSupplier(
                zid, startDate, endDate, supplierId, store, status, pageable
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


    // ---------------------------------------------------------------- GRN create / update / read

    /** Creates a GRN when the request has no GRN number, otherwise updates it. Returns the GRN number. */
    @Transactional
    public String createOrUpdateGrn(HeaderRequest headerRequest) {
        String grnNumber = headerRequest.getXgrnnum();
        return grnNumber == null || grnNumber.isEmpty() ? createGrn(headerRequest) : updateGrn(headerRequest);
    }

    private String createGrn(HeaderRequest headerRequest) {
        if (headerRequest.getXwh() == null || headerRequest.getXwh().isEmpty()) {
            throw new BusinessRuleException("Please select store!", headerRequest.getXgrnnum());
        }
        if (hasDuplicateItems(headerRequest.getItems())) {
            throw new BusinessRuleException("Duplicate items found in the GRN request.", headerRequest.getXgrnnum());
        }
        validateGrnItems(headerRequest.getItems(), headerRequest.getZid());

        String generatedKey = generateTransactionNumber("receiveheader", "xgrnnum", "GRN-", 6);

        Receiveheader header = new Receiveheader();
        header.setXstatusgrn("Open");
        header.setXref(headerRequest.getXref());
        header.setXnote(headerRequest.getXnote());
        header.setXwh(headerRequest.getXwh());
        header.setZid(headerRequest.getZid());
        header.setXgrnnum(generatedKey);
        header.setXcus(headerRequest.getXcus());
        header.setXdate(headerRequest.getXdate());
        repository.save(header);
        changeLogService.logChanges(CurrentUser.username(), "receiveheader", generatedKey, null, null, header);

        int rowNumber = 1;
        for (DetailItemRequest item : headerRequest.getItems()) {
            Receivedetail detail = newDetail(item, header, rowNumber++, generatedKey);
            detailRepository.save(detail);
            changeLogService.logChanges(CurrentUser.username(), "receivedetail", generatedKey, detail.getXrow() + " ", null, detail);
        }
        return generatedKey;
    }

    private String updateGrn(HeaderRequest headerRequest) {
        String grnNumber = headerRequest.getXgrnnum();
        if (headerRequest.getXwh() == null || headerRequest.getXwh().isEmpty()) {
            throw new BusinessRuleException("Please select store!", grnNumber);
        }
        if (hasDuplicateItems(headerRequest.getItems())) {
            throw new BusinessRuleException("Duplicate items found in the GRN request.", grnNumber);
        }
        validateGrnItems(headerRequest.getItems(), headerRequest.getZid());

        Receiveheader existingHeader = repository.findHeaderByZidAndXgrnnum(headerRequest.getZid(), grnNumber);
        if (existingHeader == null) {
            throw new BusinessRuleException("GRN not found.", grnNumber);
        }

        existingHeader.setXref(headerRequest.getXref());
        existingHeader.setXnote(headerRequest.getXnote());
        existingHeader.setXwh(headerRequest.getXwh());
        existingHeader.setXcus(headerRequest.getXcus());
        existingHeader.setXdate(headerRequest.getXdate());
        repository.save(existingHeader);
        changeLogService.logChanges(CurrentUser.username(), "receiveheader", grnNumber, null, existingHeader, headerRequest);

        List<Receivedetail> existingDetails = detailRepository.findByZidAndXgrnnum(headerRequest.getZid(), grnNumber);
        Map<String, Receivedetail> existingDetailMap = existingDetails.stream()
                .collect(Collectors.toMap(Receivedetail::getXitem, detail -> detail));
        int maxRowNumber = existingDetails.stream().mapToInt(Receivedetail::getXrow).max().orElse(0);
        Set<String> requestItems = headerRequest.getItems().stream()
                .map(DetailItemRequest::getXitem)
                .collect(Collectors.toSet());

        for (DetailItemRequest item : headerRequest.getItems()) {
            Receivedetail detail = existingDetailMap.get(item.getXitem());
            if (detail != null) {
                detail.setXqtygrn(item.getXqtygrn());
                detail.setXrate(item.getXrate());
                detail.setXrategrn(item.getXrate());
                detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
                detailRepository.save(detail);
                changeLogService.logChanges(CurrentUser.username(), "receivedetail", grnNumber, detail.getXrow() + " ", detail, item);
            } else {
                Receivedetail added = newDetail(item, existingHeader, ++maxRowNumber, grnNumber);
                detailRepository.save(added);
                changeLogService.logChanges(CurrentUser.username(), "receivedetail", grnNumber, added.getXrow() + " ", null, added);
            }
        }

        for (Receivedetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                detailRepository.delete(existingDetail);
            }
        }
        return grnNumber;
    }

    /** A GRN with its lines and supplier name, for the edit screen. */
    public HeaderResponse getGrn(int zid, String grnNumber) {
        HeaderCusDTO dto = repository.findHeaderWithCustomerName(zid, grnNumber);
        if (dto == null) {
            throw new BusinessRuleException("GRN not found with number: " + grnNumber, grnNumber);
        }
        Receiveheader header = dto.getHeader();
        String supName = dto.getSupplierName();

        List<DetailResponse> detailResponses = detailRepository.findDetailsWithItem(zid, grnNumber).stream()
                .map(row -> {
                    Receivedetail detail = (Receivedetail) row[0];
                    Product item = (Product) row[1];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXqtygrn(detail.getXqtygrn());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());

        HeaderResponse response = new HeaderResponse();
        response.setXgrnnum(header.getXgrnnum());
        response.setXref(header.getXref());
        response.setXorg(supName);
        response.setXcusdesc(supName);
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setDetails(detailResponses);
        return response;
    }

    private static boolean hasDuplicateItems(List<DetailItemRequest> items) {
        if (items == null) {
            return false; // reported as "No items provided" by validateGrnItems
        }
        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                return true;
            }
        }
        return false;
    }

    private void validateGrnItems(List<DetailItemRequest> items, int zid) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("No items provided in the GRN request.");
        }
        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : items) {
            if (!masterData.productExists(zid, item.getXitem())) {
                throw new BusinessRuleException("Item " + item.getXitem() + " does not exist in the product master.");
            }
            String productName = masterData.findProduct(zid, item.getXitem()).getXdesc();
            if (!itemSet.add(item.getXitem())) {
                throw new BusinessRuleException("Item " + productName + " is duplicated in the GRN request.");
            }
            if (item.getXqtygrn() == null || item.getXqtygrn().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("Item quantity for " + productName + " cannot be less than or equal to 0.");
            }
            if (item.getXrate() == null || item.getXrate().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessRuleException("Item rate for " + productName + " cannot be less than or equal to 0.");
            }
        }
    }

    private static Receivedetail newDetail(DetailItemRequest item, Receiveheader header, int rowNumber, String grnNumber) {
        Receivedetail detail = new Receivedetail();
        detail.setXgrnnum(grnNumber);
        detail.setZid(header.getZid());
        detail.setXrow(rowNumber);
        detail.setXitem(item.getXitem());
        detail.setXqtygrn(item.getXqtygrn());
        detail.setXrate(item.getXrate());
        detail.setXrategrn(item.getXrate());
        detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
        return detail;
    }
}
