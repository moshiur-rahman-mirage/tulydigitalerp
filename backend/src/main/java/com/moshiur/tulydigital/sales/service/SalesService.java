package com.moshiur.tulydigital.sales.service;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.masterdata.MasterDataLookup;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.shared.security.CurrentUser;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.exception.NotFoundException;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.sales.dto.SalesHeaderDto;
import com.moshiur.tulydigital.sales.dto.SalesHeaderRequest;
import com.moshiur.tulydigital.sales.dto.SalesDetailItemRequest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import com.moshiur.tulydigital.shared.exception.DatabaseErrors;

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

    private final MasterDataLookup masterData;

    private final ChangeLogService changeLogService;

    public SalesService(SalesRepository headerRepository, SalesDetailRepository detailRepository, JdbcTemplate jdbcTemplate,
                        MasterDataLookup masterData, ChangeLogService changeLogService) {
        this.headerRepository = headerRepository;
        this.detailRepository = detailRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.masterData = masterData;
        this.changeLogService = changeLogService;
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
            // Business-rule failures raised by the procedure keep their message; other database errors stay internal.
            throw new ReturnConfirmationException(DatabaseErrors.userMessage(ex), ex);
        } catch (IllegalArgumentException ex) {
            throw new ReturnConfirmationException("Invalid input: " + ex.getMessage(), ex);
        }
    }


    public Page<HeaderResponse> generateReport(int zid, LocalDate startDate, LocalDate endDate,
                                               String supplierId, String store,String type, String status,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = headerRepository.findHeadersByDateAndSupplier(
                zid, startDate, endDate, supplierId, store, type, status, pageable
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


    // ---------------------------------------------------------------- invoice create / update / read / confirm

    /** Creates a sales invoice ("Sales") or sales return; returns the generated INV-/SLR- number. */
    @Transactional
    public String createInvoice(SalesHeaderRequest request) {
        validateHeader(request);
        validateDuplicateItems(request.getItems());
        validateItemsExistInProductMaster(request.getItems(), request.getZid());

        String prefix = request.getXtype().equals("Sales") ? "INV-" : "SLR-";
        String invoiceNumber = generateTransactionNumber("salesheader", "xinvoicenumber", prefix, 6);

        validateCustomerExists(request.getZid(), request.getXcus());
        SalesHeader header = new SalesHeader();
        header.setXstatussales("Open");
        header.setXref(request.getXref());
        header.setXnote(request.getXnote());
        header.setXwh(request.getXwh());
        header.setZid(request.getZid());
        header.setXinvoicenumber(invoiceNumber);
        header.setXcus(request.getXcus());
        header.setXdate(request.getXdate());
        header.setXtype(request.getXtype());
        headerRepository.save(header);
        changeLogService.logChanges(CurrentUser.username(), "salesheader", invoiceNumber, null, null, header);

        int rowNumber = 1;
        for (SalesDetailItemRequest item : request.getItems()) {
            SalesDetail detail = new SalesDetail();
            detail.setXinvoicenumber(invoiceNumber);
            detail.setZid(header.getZid());
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXsize(item.getXsize());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
            detailRepository.save(detail);
            changeLogService.logChanges(CurrentUser.username(), "salesdetail", invoiceNumber, rowNumber + "", null, detail);
        }
        return invoiceNumber;
    }

    /** Updates an invoice's header and lines: changed lines are updated, new ones added, missing ones deleted. */
    @Transactional
    public String updateInvoice(SalesHeaderRequest request) {
        String invoiceNumber = request.getXinvoicenumber();
        validateHeader(request);
        if (invoiceNumber == null || invoiceNumber.isEmpty()) {
            throw new BusinessRuleException("Invoice number is required for update.");
        }
        validateDuplicateItems(request.getItems());
        validateItemsExistInProductMaster(request.getItems(), request.getZid());

        SalesHeader existingHeader = headerRepository.findByZidAndXinvoicenumber(request.getZid(), invoiceNumber);
        if (existingHeader == null) {
            throw new BusinessRuleException("Sales invoice not found.");
        }
        changeLogService.logChanges(CurrentUser.username(), "salesheader", invoiceNumber, null, existingHeader, request);

        validateCustomerExists(request.getZid(), request.getXcus());
        existingHeader.setXref(request.getXref());
        existingHeader.setXnote(request.getXnote());
        existingHeader.setXwh(request.getXwh());
        existingHeader.setXcus(request.getXcus());
        existingHeader.setXdate(request.getXdate());
        headerRepository.save(existingHeader);

        List<SalesDetail> existingDetails = detailRepository.findByZidAndXinvoicenumber(request.getZid(), invoiceNumber);
        Map<String, SalesDetail> existingDetailMap = existingDetails.stream()
                .collect(Collectors.toMap(SalesDetail::getXitem, detail -> detail));
        int maxRowNumber = existingDetails.stream().mapToInt(SalesDetail::getXrow).max().orElse(0);
        Set<String> requestItems = request.getItems().stream()
                .map(SalesDetailItemRequest::getXitem)
                .collect(Collectors.toSet());

        Integer zid = existingHeader.getZid();
        for (SalesDetailItemRequest item : request.getItems()) {
            SalesDetail detail = existingDetailMap.get(item.getXitem());
            if (detail != null) {
                detail.setXqty(item.getXqty());
                detail.setXrate(item.getXrate());
                detail.setXsize(item.getXsize());
                detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                detailRepository.save(detail);
                changeLogService.logChanges(CurrentUser.username(), "salesdetail", invoiceNumber, detail.getXrow() + "", detail, item);
            } else {
                int rowNumber = ++maxRowNumber;
                SalesDetail newDetail = new SalesDetail();
                newDetail.setXinvoicenumber(invoiceNumber);
                newDetail.setZid(zid);
                newDetail.setXrow(rowNumber);
                newDetail.setXitem(item.getXitem());
                newDetail.setXqty(item.getXqty());
                newDetail.setXrate(item.getXrate());
                newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                detailRepository.save(newDetail);
                changeLogService.logChanges(CurrentUser.username(), "salesdetail", invoiceNumber, rowNumber + "", null, newDetail);
            }
        }

        for (SalesDetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                detailRepository.delete(existingDetail);
                changeLogService.logChanges(CurrentUser.username(), "salesdetail", existingDetail.getXinvoicenumber(),
                        existingDetail.getXrow() + "", existingDetail, null);
            }
        }
        return invoiceNumber;
    }

    /** An invoice with its lines and customer details, for the edit and print screens. */
    public HeaderResponse getInvoice(int zid, String inv) {
        SalesHeaderDto dto = headerRepository.findHeaderWithCustomerName(zid, inv);
        if (dto == null) {
            throw new NotFoundException("Invoice not found with number: " + inv);
        }
        SalesHeader header = dto.getHeader();

        List<DetailResponse> detailResponses = detailRepository.findDetailsWithInvoice(zid, inv).stream()
                .map(row -> {
                    SalesDetail detail = (SalesDetail) row[0];
                    Product item = (Product) row[1];
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXqty(detail.getXqty());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    return detailResponse;
                })
                .collect(Collectors.toList());

        HeaderResponse response = new HeaderResponse();
        response.setXinvoicenumber(header.getXinvoicenumber());
        response.setXref(header.getXref());
        response.setXcus(dto.getXcus());
        response.setXorg(dto.getCustomerName());
        response.setCusphone(dto.getXphone());
        response.setAddress(dto.getXmadd());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setDetails(detailResponses);
        return response;
    }

    /** Records the confirmation in the change log, then confirms through the {@code sales_confirm} procedure. */
    public HeaderRequest confirmInvoice(ConfirmTrnDto confirmTrn) {
        changeLogService.logChanges(CurrentUser.username(), "salesheader", confirmTrn.getXgrnnum(), null, null, confirmTrn);
        return confirm(confirmTrn.getZid(), confirmTrn.getZemail(), confirmTrn.getXgrnnum(),
                confirmTrn.getXdate(), confirmTrn.getXwh(), confirmTrn.getLen());
    }

    private static void validateHeader(SalesHeaderRequest request) {
        if (request.getXwh().isEmpty()) {
            throw new BusinessRuleException("Store is mandatory.");
        } else if (request.getXdate().isAfter(LocalDate.now())) {
            throw new BusinessRuleException("Future Date is not allowed!");
        } else if (request.getXcus().isEmpty()) {
            throw new BusinessRuleException("Please select customer to create invoice.");
        }
    }

    private static void validateDuplicateItems(List<SalesDetailItemRequest> items) {
        Set<String> itemSet = new HashSet<>();
        for (SalesDetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                throw new BusinessRuleException("Item " + item.getXitem() + " is duplicated in the sales request.");
            }
        }
    }

    private void validateItemsExistInProductMaster(List<SalesDetailItemRequest> items, Integer zid) {
        for (SalesDetailItemRequest item : items) {
            if (!masterData.productExists(zid, item.getXitem())) {
                throw new BusinessRuleException("Item " + item.getXitem() + " does not exist in the product master.");
            }
            if (item.getXqty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("Item quantity cannot be less than or equal to 0.");
            }
        }
    }

    private void validateCustomerExists(Integer zid, String xcus) {
        if (!masterData.customerExists(zid, xcus)) {
            throw new BusinessRuleException("Customer " + xcus + " does not exist in the customer master.");
        }
    }
}
