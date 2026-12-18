package com.moshiur.tulydigital.inventory.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.shared.security.CurrentUser;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.exception.NotFoundException;
import com.moshiur.tulydigital.shared.dto.DetailItemRequest;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.inventory.dto.HeaderCusDTO;
import org.springframework.transaction.annotation.Transactional;

import com.moshiur.tulydigital.shared.exception.DatabaseErrors;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.shared.dto.DetailResponse;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.shared.exception.ReturnConfirmationException;
import com.moshiur.tulydigital.inventory.domain.ReturnDetail;
import com.moshiur.tulydigital.inventory.repository.ReturnDetailRepository;
import com.moshiur.tulydigital.inventory.domain.ReturnHeaderId;
import com.moshiur.tulydigital.inventory.repository.ReturnHeaderRepository;
import com.moshiur.tulydigital.inventory.domain.Returnheader;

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
public class ReturnService extends CommonServiceImpl<Returnheader, ReturnHeaderId>{

    @Autowired
    private ReturnHeaderRepository returnHeaderRepository;

    @Autowired
    private ReturnDetailRepository returnDetailRepository;

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall simpleJdbcCall;


    @PersistenceContext
    private EntityManager entityManager;

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private final ChangeLogService changeLogService;

    public ReturnService(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource,
                         ChangeLogService changeLogService) {
        this.jdbcTemplate = jdbcTemplate;
        this.changeLogService = changeLogService;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.simpleJdbcCall = new SimpleJdbcCall(dataSource)
                .withProcedureName("return_confirm")
                .declareParameters(
                        new SqlParameter("v_zid", Types.INTEGER),
                        new SqlParameter("v_user", Types.VARCHAR),
                        new SqlParameter("v_trxnnum", Types.VARCHAR),
                        new SqlParameter("v_date", Types.DATE),
                        new SqlParameter("v_wh", Types.VARCHAR),
                        new SqlParameter("v_trnlength", Types.INTEGER)
                );
    }


    public Returnheader confirmReturn(int zid, String user, String trnnum, LocalDate date, String wh, int trnlength) {
        try {
            // Call the stored procedure
            String callSql = "CALL return_confirm(?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(callSql, zid, user, trnnum, date, wh, trnlength);

            // Fetch the updated return header
            String fetchSql = "SELECT xtrnxnum, xstatus FROM returnheader WHERE zid = ? AND xtrnxnum = ?";
            return jdbcTemplate.queryForObject(fetchSql, new Object[]{zid, trnnum}, (rs, rowNum) -> {
                Returnheader response = new Returnheader();
                response.setXtrnxnum(rs.getString("xtrnxnum"));
                response.setXstatus(rs.getString("xstatus"));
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
    public JpaRepository<Returnheader, ReturnHeaderId> getRepository() {
        return returnHeaderRepository;
    }

    @Override
    protected String getTableName() {
        return "Returnheader";
    }

    @Override
    protected RowMapper<Returnheader> getRowMapper() {
        return new BeanPropertyRowMapper<>(Returnheader.class);
    }




    public Page<HeaderXcusDto> getAllFilteredReturn(
            int zid, String user, String superior, String status,
            String xwh, LocalDate fromDate, LocalDate toDate, String xcus,
            int page, int size, String sortBy, boolean ascending) {


        StringBuilder sql = new StringBuilder("SELECT new com.moshiur.tulydigital.shared.dto.HeaderXcusDto(" +
                "p.zid,p.xtrnxnum, p.xgrnnum, p.xdate, s.xcus, s.xorg, p.xwh, x.xlong, p.xstatus, " +
                "p.zauserid) " +
                "FROM Returnheader p " +
                "left JOIN Party s ON p.zid = s.zid AND p.xcus = s.xcus " +
                "left JOIN Codes x ON p.zid = x.zid AND p.xwh = x.xcode AND x.xtype = 'Branch' " +
                "WHERE p.zid = :zid");

        // Add conditions dynamically based on parameters
        if (user != null && !user.isEmpty()) sql.append(" AND p.zauserid = :user");
        if (superior != null && !superior.isEmpty()) sql.append(" AND p.xsuperiorsp = :superior");
        if (status != null && !status.isEmpty()) sql.append(" AND p.xstatus = :status");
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
            sql.append(" ORDER BY p.xtrnxnum ASC"); // Default sorting if no sortBy provided
        }

        // Data query with pagination
        TypedQuery<HeaderXcusDto> query = entityManager.createQuery(sql.toString(), HeaderXcusDto.class);
        query.setParameter("zid", zid);
        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (superior != null && !superior.isEmpty()) query.setParameter("superior", superior);
        if (status != null && !status.isEmpty()) query.setParameter("status", status);
        if (xwh != null && !xwh.isEmpty()) query.setParameter("xwh", xwh);
        if (xcus != null && !xcus.isEmpty()) query.setParameter("xcus", xcus);
        if (fromDate != null) query.setParameter("fromDate", fromDate);
        if (toDate != null) query.setParameter("toDate", toDate);

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<HeaderXcusDto> results = query.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }





    public Page<HeaderResponse> generateReport(int zid, LocalDate startDate, LocalDate endDate,
                                               String supplierId, String store, String status,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = returnHeaderRepository.findHeadersByDateAndSupplier(
                zid, startDate, endDate, supplierId, store, status, pageable
        );

        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    Returnheader header = (Returnheader) result[0];
                    String supplierName = (String) result[1];
                    String supplierAddress = (String) result[2];

                    HeaderResponse response = convertToHeaderResponse(header);
                    response.setXcusdesc(supplierName);
                    response.setXmadd(supplierAddress);

                    List<Object[]> details = returnDetailRepository.findDetailsByHeader(
                            header.getXtrnxnum(), header.getZid()
                    );
                    response.setDetails(convertToDetailResponses(details));
                    return response;
                })
                .collect(Collectors.toList());

        // Return a Page of HeaderResponse objects.
        return new PageImpl<>(headerResponses, pageable, headersWithSupplier.getTotalElements());
    }

    private HeaderResponse convertToHeaderResponse(Returnheader header) {
        HeaderResponse response = new HeaderResponse();
        response.setXtrnxnum(header.getXtrnxnum());
        response.setXstatus(header.getXstatus());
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
                    ReturnDetail detail = (ReturnDetail) result[0];
                    String xdesc = (String) result[1];
                    String xunitpur = (String) result[2];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(xdesc);
                    detailResponse.setXqty(detail.getXqty());
                    detailResponse.setXunitpur(xunitpur);
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());
    }


    // ---------------------------------------------------------------- purchase return create / update / read / confirm

    /** Creates a return when the request has no return number, otherwise updates it. Returns the return number. */
    @Transactional
    public String createOrUpdateReturn(HeaderRequest headerRequest) {
        String returnNumber = headerRequest.getXtrnxnum();
        return returnNumber == null || returnNumber.isEmpty() ? createReturn(headerRequest) : updateReturn(headerRequest);
    }

    private String createReturn(HeaderRequest headerRequest) {
        rejectDuplicateItems(headerRequest.getItems());

        String generatedKey = generateTransactionNumber("returnheader", "xtrnxnum", "RTN-", 6);

        Returnheader header = new Returnheader();
        header.setXstatus("Open");
        header.setXref(headerRequest.getXref());
        header.setXnote(headerRequest.getXnote());
        header.setXwh(headerRequest.getXwh());
        header.setZid(headerRequest.getZid());
        header.setXtrnxnum(generatedKey);
        header.setXcus(headerRequest.getXcus());
        header.setXdate(headerRequest.getXdate());
        header.setZauserid(headerRequest.getZauserid());
        returnHeaderRepository.save(header);
        changeLogService.logChanges(CurrentUser.username(), "returnheader", generatedKey, null, null, header);

        int rowNumber = 1;
        for (DetailItemRequest item : headerRequest.getItems()) {
            ReturnDetail detail = newDetail(item, generatedKey, header.getZid(), rowNumber++);
            returnDetailRepository.save(detail);
            changeLogService.logChanges(CurrentUser.username(), "returndetail", generatedKey, rowNumber + "", null, detail);
        }
        return generatedKey;
    }

    private String updateReturn(HeaderRequest headerRequest) {
        String rtnNumber = headerRequest.getXtrnxnum();
        rejectDuplicateItems(headerRequest.getItems());

        Returnheader existingHeader = returnHeaderRepository.findHeaderByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
        if (existingHeader == null) {
            throw new BusinessRuleException("Return not found.");
        }
        changeLogService.logChanges(CurrentUser.username(), "returnheader", rtnNumber, null, existingHeader, headerRequest);

        existingHeader.setXref(headerRequest.getXref());
        existingHeader.setXnote(headerRequest.getXnote());
        existingHeader.setXwh(headerRequest.getXwh());
        existingHeader.setXcus(headerRequest.getXcus());
        existingHeader.setXdate(headerRequest.getXdate());
        returnHeaderRepository.save(existingHeader);

        List<ReturnDetail> existingDetails = returnDetailRepository.findByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
        Map<String, ReturnDetail> existingDetailMap = existingDetails.stream()
                .collect(Collectors.toMap(ReturnDetail::getXitem, detail -> detail));
        int maxRowNumber = existingDetails.stream().mapToInt(ReturnDetail::getXrow).max().orElse(0);
        Set<String> requestItems = headerRequest.getItems().stream()
                .map(DetailItemRequest::getXitem)
                .collect(Collectors.toSet());

        for (DetailItemRequest item : headerRequest.getItems()) {
            ReturnDetail detail = existingDetailMap.get(item.getXitem());
            if (detail != null) {
                detail.setXqty(item.getXqty());
                detail.setXrate(item.getXrate());
                detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                returnDetailRepository.save(detail);
                changeLogService.logChanges(CurrentUser.username(), "returndetail", rtnNumber, detail.getXrow() + "", detail, item);
            } else {
                ReturnDetail added = newDetail(item, rtnNumber, existingHeader.getZid(), ++maxRowNumber);
                returnDetailRepository.save(added);
                changeLogService.logChanges(CurrentUser.username(), "returndetail", rtnNumber, added.getXrow() + "", null, added);
            }
        }

        for (ReturnDetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                returnDetailRepository.delete(existingDetail);
                changeLogService.logChanges(CurrentUser.username(), "returndetail", rtnNumber, existingDetail.getXrow() + "", existingDetail, null);
            }
        }
        return rtnNumber;
    }

    /** A return with its lines and supplier name, for the edit screen. */
    public HeaderResponse getReturn(int zid, String rtnNumber) {
        HeaderCusDTO dto = returnHeaderRepository.findHeaderWithCustomerName(zid, rtnNumber);
        if (dto == null) {
            throw new NotFoundException("Return not found with number: " + rtnNumber);
        }
        Returnheader header = dto.getReturnHeader();
        String supName = dto.getSupplierName();

        List<DetailResponse> detailResponses = returnDetailRepository.findDetailsWithItem(zid, rtnNumber).stream()
                .map(row -> {
                    ReturnDetail detail = (ReturnDetail) row[0];
                    Product item = (Product) row[1];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXqty(detail.getXqty());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());

        HeaderResponse response = new HeaderResponse();
        response.setXtrnxnum(header.getXtrnxnum());
        response.setXref(header.getXref());
        response.setXorg(supName);
        response.setXcusdesc(supName);
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setZauserid(header.getZauserid());
        response.setDetails(detailResponses);
        return response;
    }

    /**
     * Confirms a return through the {@code return_confirm} procedure and records it in the change log.
     * A rule failure raised by the procedure is reported with its message (format "Raised Exception: ... END_ERROR").
     */
    public Returnheader confirm(ConfirmTrnDto confirmTrn) {
        String trnnum = confirmTrn.getXtrnxnum();
        Returnheader returnHeader;
        try {
            returnHeader = confirmReturn(confirmTrn.getZid(), confirmTrn.getZemail(), trnnum,
                    confirmTrn.getXdate(), confirmTrn.getXwh(), confirmTrn.getLen());
        } catch (ReturnConfirmationException e) {
            if (DatabaseErrors.isDatabaseError(e) && DatabaseErrors.classify(e).isEmpty()) {
                throw e; // not a business-rule failure: reported as a server error
            }
            throw new BusinessRuleException(procedureMessage(e.getMessage()), trnnum, e);
        }
        changeLogService.logChanges(CurrentUser.username(), "returnheader", trnnum, null, null, returnHeader);
        return returnHeader;
    }

    private static String procedureMessage(String fullErrorMessage) {
        String prefix = "Raised Exception: ";
        String delimiter = "END_ERROR";
        if (fullErrorMessage != null && fullErrorMessage.contains(delimiter)) {
            return fullErrorMessage.substring(fullErrorMessage.indexOf(prefix) + prefix.length(), fullErrorMessage.indexOf(delimiter)).trim();
        }
        return fullErrorMessage;
    }

    private static void rejectDuplicateItems(List<DetailItemRequest> items) {
        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                throw new BusinessRuleException("Item " + item.getXitem() + " is duplicated in the Return request.");
            }
        }
    }

    private static ReturnDetail newDetail(DetailItemRequest item, String rtnNumber, Integer zid, int rowNumber) {
        ReturnDetail detail = new ReturnDetail();
        detail.setXtrnxnum(rtnNumber);
        detail.setZid(zid);
        detail.setXrow(rowNumber);
        detail.setXitem(item.getXitem());
        detail.setXqty(item.getXqty());
        detail.setXrate(item.getXrate());
        detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
        return detail;
    }
}
