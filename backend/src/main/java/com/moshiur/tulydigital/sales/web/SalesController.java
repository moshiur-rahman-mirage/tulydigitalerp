package com.moshiur.tulydigital.sales.web;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.DetailResponse;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.MasterDataLookup;
import com.moshiur.tulydigital.sales.domain.SalesDetail;
import com.moshiur.tulydigital.sales.dto.SalesDetailItemRequest;
import com.moshiur.tulydigital.sales.repository.SalesDetailRepository;
import com.moshiur.tulydigital.sales.domain.SalesHeader;
import com.moshiur.tulydigital.sales.dto.SalesHeaderDto;
import com.moshiur.tulydigital.sales.domain.SalesHeaderId;
import com.moshiur.tulydigital.sales.dto.SalesHeaderRequest;
import com.moshiur.tulydigital.sales.repository.SalesRepository;
import com.moshiur.tulydigital.sales.service.SalesService;
import com.moshiur.tulydigital.shared.security.CurrentUser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/sales")
public class SalesController extends BaseController<SalesHeader, SalesHeaderId> {


    private final SalesService salesService;


    private final SalesRepository headerRepository;


    private final SalesDetailRepository detailRepository;


    private final MasterDataLookup masterData;




    private final ChangeLogService changeLogService;

    public SalesController(SalesService salesService, SalesRepository headerRepository, SalesDetailRepository detailRepository, MasterDataLookup masterData, ChangeLogService changeLogService) {
        this.salesService = salesService;
        this.headerRepository = headerRepository;
        this.detailRepository = detailRepository;
        this.masterData = masterData;
        this.changeLogService = changeLogService;
    }

    /**
     * Creates a new Sales Invoice.
     *
     * @param salesHeaderRequest The request body containing Sales Invoice details.
     * @return ResponseEntity with the generated Invoice number or an error message.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {

        validateHeader(salesHeaderRequest);

        validateDuplicateItems(salesHeaderRequest.getItems());

        validateItemsExistInProductMaster(salesHeaderRequest.getItems(), salesHeaderRequest.getZid());

        String prefix = salesHeaderRequest.getXtype().equals("Sales") ? "INV-" : "SLR-";
        String generatedInvoiceNumber = salesService.generateTransactionNumber("salesheader", "xinvoicenumber", prefix, 6);
        SalesHeader header = createSalesHeader(salesHeaderRequest, generatedInvoiceNumber);
        headerRepository.save(header);

        changeLogService.logChanges(
                CurrentUser.username(), // Replace with actual user ID
                "salesheader",
                generatedInvoiceNumber,
                null, // No row for header
                null, // Old data is null for POST
                header
        );

        // Create and save the Sales Details
        createSalesDetails(salesHeaderRequest.getItems(), generatedInvoiceNumber, header.getZid());
        ApiResponse response = new ApiResponse(generatedInvoiceNumber, "Invoice created successfully!");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }




    /**
     * Updates an existing Sales Invoice.
     *
     * @param salesHeaderRequest The request body containing updated Sales Invoice details.
     * @return ResponseEntity with the Invoice number or an error message.
     */
    @PostMapping("/update")
    public ResponseEntity<?> updateSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {
        try {
            String invoiceNumber = salesHeaderRequest.getXinvoicenumber();

            validateHeader(salesHeaderRequest);

            // Validate the Invoice number
            validateInvoiceNumber(invoiceNumber);

            // Validate for duplicate items in the request
            validateDuplicateItems(salesHeaderRequest.getItems());

            // Validate if items exist in the product master
            validateItemsExistInProductMaster(salesHeaderRequest.getItems(), salesHeaderRequest.getZid());

            // Fetch the existing Sales Header
            SalesHeader existingHeader = getExistingSalesHeader(salesHeaderRequest.getZid(), invoiceNumber);

            // Log the old data before updating
            changeLogService.logChanges(
                    CurrentUser.username(),// Replace with actual user ID
                    "salesheader",
                    invoiceNumber,
                    null, // No row for header
                    existingHeader, // Old data
                    salesHeaderRequest // New data
            );

            // Update the Sales Header
            updateSalesHeader(existingHeader, salesHeaderRequest);
            headerRepository.save(existingHeader);

            // Fetch existing Sales Details
            List<SalesDetail> existingDetails = detailRepository.findByZidAndXinvoicenumber(salesHeaderRequest.getZid(), invoiceNumber);
            Map<String, SalesDetail> existingDetailMap = mapExistingDetails(existingDetails);

            // Process items from the request
            int maxRowNumber = getMaxRowNumber(existingDetails);
            Set<String> requestItems = getRequestItems(salesHeaderRequest.getItems());

            // Update or create Sales Details
            updateOrCreateSalesDetails(salesHeaderRequest.getItems(), existingDetailMap, invoiceNumber, existingHeader.getZid(), maxRowNumber);

            // Delete removed items
            deleteRemovedItems(existingDetails, requestItems);

//            return ResponseEntity.ok(invoiceNumber+" Updated successfully!");
            ApiResponse response = new ApiResponse(invoiceNumber, "Invoice updated successfully!");
            return new ResponseEntity<>(response, HttpStatus.OK);


        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("An error occurred while updating the sales invoice.");
        }
    }

    /**
     * Creates or updates a Sales Invoice based on the presence of an Invoice number.
     *
     * @param headerRequest The request body containing Sales Invoice details.
     * @return ResponseEntity with the Invoice number or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody SalesHeaderRequest headerRequest) {
        String invNum = headerRequest.getXinvoicenumber();
        if (invNum == null || invNum.isEmpty()) {
            return createSales(headerRequest);
        } else {
            return updateSales(headerRequest);
        }
    }

    @Override
    protected CommonService<SalesHeader, SalesHeaderId> getService() {
        return salesService;
    }

    /**
     * Validates for duplicate items in the request.
     *
     * @param items The list of items in the request.
     */
    private void validateDuplicateItems(List<SalesDetailItemRequest> items) {
        Set<String> itemSet = new HashSet<>();
        for (SalesDetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the sales request.");
            }
        }
    }


    private void validateHeader(SalesHeaderRequest salesHeaderRequest){
        if(salesHeaderRequest.getXwh().isEmpty() || salesHeaderRequest.getXwh().isEmpty()){
            throw new IllegalArgumentException("Store is mandatory.");
        } else if (salesHeaderRequest.getXdate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Future Date is not allowed!");
        } else if (salesHeaderRequest.getXcus().isEmpty() || salesHeaderRequest.getXcus().isEmpty()) {
            throw new IllegalArgumentException("Please select customer to create invoice.");
        }
    }

    /**
     * Creates a Sales Header from the request.
     *
     * @param salesHeaderRequest The request body containing Sales Header details.
     * @param invoiceNumber      The generated Invoice number.
     * @return The created Sales Header.
     */
    private SalesHeader createSalesHeader(SalesHeaderRequest salesHeaderRequest, String invoiceNumber) {
        SalesHeader header = new SalesHeader();
        header.setXstatussales("Open");
        validateCustomerExists(salesHeaderRequest.getZid(), salesHeaderRequest.getXcus());
        header.setXref(salesHeaderRequest.getXref());
        header.setXnote(salesHeaderRequest.getXnote());
        header.setXwh(salesHeaderRequest.getXwh());
        header.setZid(salesHeaderRequest.getZid());
        header.setXinvoicenumber(invoiceNumber);
        header.setXcus(salesHeaderRequest.getXcus());
        header.setXdate(salesHeaderRequest.getXdate());
        header.setXtype(salesHeaderRequest.getXtype());
        return header;
    }

    /**
     * Creates Sales Details from the request.
     *
     * @param items          The list of items in the request.
     * @param invoiceNumber  The Invoice number.
     * @param zid            The zone ID.
     */
    private void createSalesDetails(List<SalesDetailItemRequest> items, String invoiceNumber, Integer zid) {
        int rowNumber = 1;
        for (SalesDetailItemRequest item : items) {
            SalesDetail detail = new SalesDetail();
            detail.setXinvoicenumber(invoiceNumber);
            detail.setZid(zid);
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXsize(item.getXsize());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
            detailRepository.save(detail);

            // Log the creation of each Sales Detail
            changeLogService.logChanges(
                    CurrentUser.username(),// Replace with actual user ID
                    "salesdetail",
                    invoiceNumber,
                    rowNumber+"", // Row number for detail
                    null,
                    detail
            );
        }
    }

    /**
     * Validates the Invoice number.
     *
     * @param invoiceNumber The Invoice number.
     */
    private void validateInvoiceNumber(String invoiceNumber) {
        if (invoiceNumber == null || invoiceNumber.isEmpty()) {
            throw new IllegalArgumentException("Invoice number is required for update.");
        }
    }

    /**
     * Fetches the existing Sales Header.
     *
     * @param zid           The zone ID.
     * @param invoiceNumber The Invoice number.
     * @return The existing Sales Header.
     */
    private SalesHeader getExistingSalesHeader(Integer zid, String invoiceNumber) {
        SalesHeader existingHeader = headerRepository.findByZidAndXinvoicenumber(zid, invoiceNumber);
        if (existingHeader == null) {
            throw new IllegalArgumentException("Sales invoice not found.");
        }
        return existingHeader;
    }

    /**
     * Updates the Sales Header from the request.
     *
     * @param existingHeader      The existing Sales Header.
     * @param salesHeaderRequest  The request body containing updated Sales Header details.
     */
    private void updateSalesHeader(SalesHeader existingHeader, SalesHeaderRequest salesHeaderRequest) {
        validateCustomerExists(salesHeaderRequest.getZid(), salesHeaderRequest.getXcus());
        existingHeader.setXref(salesHeaderRequest.getXref());
        existingHeader.setXnote(salesHeaderRequest.getXnote());
        existingHeader.setXwh(salesHeaderRequest.getXwh());
        existingHeader.setXcus(salesHeaderRequest.getXcus());
        existingHeader.setXdate(salesHeaderRequest.getXdate());
    }

    /**
     * Maps existing Sales Details by item code.
     *
     * @param existingDetails The list of existing Sales Details.
     * @return A map of Sales Details by item code.
     */
    private Map<String, SalesDetail> mapExistingDetails(List<SalesDetail> existingDetails) {
        return existingDetails.stream()
                .collect(Collectors.toMap(SalesDetail::getXitem, detail -> detail));
    }

    /**
     * Validates if the customer exists in the customer master.
     *
     * @param zid  The zone ID.
     * @param xcus The customer code.
     */
    private void validateCustomerExists(Integer zid, String xcus) {
        boolean customerExists = masterData.customerExists(zid, xcus);
        if (!customerExists) {
            throw new IllegalArgumentException("Customer " + xcus + " does not exist in the customer master.");
        }
    }

    /**
     * Gets the maximum row number from existing Sales Details.
     *
     * @param existingDetails The list of existing Sales Details.
     * @return The maximum row number.
     */
    private int getMaxRowNumber(List<SalesDetail> existingDetails) {
        return existingDetails.stream()
                .mapToInt(SalesDetail::getXrow)
                .max()
                .orElse(0);
    }

    /**
     * Gets the set of item codes from the request.
     *
     * @param items The list of items in the request.
     * @return The set of item codes.
     */
    private Set<String> getRequestItems(List<SalesDetailItemRequest> items) {
        return items.stream()
                .map(SalesDetailItemRequest::getXitem)
                .collect(Collectors.toSet());
    }

    /**
     * Updates or creates Sales Details based on the request.
     *
     * @param items              The list of items in the request.
     * @param existingDetailMap  The map of existing Sales Details.
     * @param invoiceNumber      The Invoice number.
     * @param zid                The zone ID.
     * @param maxRowNumber       The maximum row number.
     */
    private void updateOrCreateSalesDetails(List<SalesDetailItemRequest> items, Map<String, SalesDetail> existingDetailMap, String invoiceNumber, Integer zid, int maxRowNumber) {
        for (SalesDetailItemRequest item : items) {
            SalesDetail detail = existingDetailMap.get(item.getXitem());
            if (detail != null) {
                // Update existing Sales Detail
                updateSalesDetail(detail, item);

                // Log the update of each Sales Detail
                changeLogService.logChanges(
                        CurrentUser.username(), // Replace with actual user ID
                        "salesdetail",
                        invoiceNumber,
                        detail.getXrow()+"", // Row number for detail
                        detail, // Old data
                        item // New data
                );
            } else {
                // Create new Sales Detail
                createNewSalesDetail(item, invoiceNumber, zid, ++maxRowNumber);
            }
        }
    }

    /**
     * Updates an existing Sales Detail.
     *
     * @param detail The existing Sales Detail.
     * @param item   The item in the request.
     */
    private void updateSalesDetail(SalesDetail detail, SalesDetailItemRequest item) {
        detail.setXqty(item.getXqty());
        detail.setXrate(item.getXrate());
        detail.setXsize(item.getXsize());
        detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
        detailRepository.save(detail);
    }

    /**
     * Creates a new Sales Detail.
     *
     * @param item          The item in the request.
     * @param invoiceNumber The Invoice number.
     * @param zid           The zone ID.
     * @param rowNumber     The row number.
     */
    private void createNewSalesDetail(SalesDetailItemRequest item, String invoiceNumber, Integer zid, int rowNumber) {
        SalesDetail newDetail = new SalesDetail();
        newDetail.setXinvoicenumber(invoiceNumber);
        newDetail.setZid(zid);
        newDetail.setXrow(rowNumber);
        newDetail.setXitem(item.getXitem());
        newDetail.setXqty(item.getXqty());
        newDetail.setXrate(item.getXrate());
        newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
        detailRepository.save(newDetail);

        // Log the creation of each new Sales Detail
        changeLogService.logChanges(
                CurrentUser.username(), // Replace with actual user ID
                "salesdetail",
                invoiceNumber,
                rowNumber+"", // Row number for detail
                null, // Old data is null for POST
                newDetail
        );
    }

    /**
     * Deletes removed items from the existing Sales Details.
     *
     * @param existingDetails The list of existing Sales Details.
     * @param requestItems    The set of item codes in the request.
     */
    private void deleteRemovedItems(List<SalesDetail> existingDetails, Set<String> requestItems) {
        for (SalesDetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                detailRepository.delete(existingDetail);

                // Log the deletion of each Sales Detail
                changeLogService.logChanges(
                        CurrentUser.username(), // Replace with actual user ID
                        "salesdetail",
                        existingDetail.getXinvoicenumber(),
                        existingDetail.getXrow()+"", // Row number for detail
                        existingDetail, // Old data
                        null // New data is null for DELETE
                );
            }
        }
    }

    /**
     * Validates if items exist in the product master.
     *
     * @param items The list of items in the request.
     * @param zid   The zone ID.
     */
    private void validateItemsExistInProductMaster(List<SalesDetailItemRequest> items, Integer zid) {
        for (SalesDetailItemRequest item : items) {
            boolean itemExists = masterData.productExists(zid, item.getXitem());
            if (!itemExists) {
                throw new IllegalArgumentException("Item " + item.getXitem() + " does not exist in the product master.");
            }
            if (item.getXqty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Item quantity cannot be less than or equal to 0.");
            }
        }
    }

    /**
     * Retrieves a paginated list of filtered Sales Invoices.
     *
     * @param zid        The zone ID.
     * @param user       Optional user filter.
     * @param status     Optional status filter.
     * @param xwh        Optional warehouse filter.
     * @param xtype      The transaction type (Sales or Sales Return).
     * @param fromDate   Optional start date filter.
     * @param toDate     Optional end date filter.
     * @param xcus       Optional customer filter.
     * @param page       The page number (default: 0).
     * @param size       The page size (default: 10).
     * @param sortBy     The field to sort by (default: "xinvoicenumber").
     * @param ascending  Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Sales Invoices.
     */
    @GetMapping("/by-filter/{zid}/{xtype}")
    public Page<HeaderXcusDto> getFilteredGrn(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @PathVariable String xtype,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xinvoicenumber") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalStatus = status.orElse("");
        String allUser = user.orElse("");
        String finalXwh = xwh.orElse("");
        LocalDate finalFromDate = fromDate
                .map(date -> {
                    try {
                        return LocalDate.parse(date);
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Invalid date format for fromDate: " + date);
                    }
                }).orElse(null);

        LocalDate finalToDate = toDate
                .map(date -> {
                    try {
                        return LocalDate.parse(date);
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Invalid date format for toDate: " + date);
                    }
                }).orElse(null);
        String finalXcus = xcus.orElse("");
        return salesService.getSalesByFilter(zid, allUser, finalStatus, finalXwh, finalFromDate, finalToDate, finalXcus, xtype, page, size, sortBy, ascending);
    }

    /**
     * Retrieves a specific Sales Invoice by its number.
     *
     * @param zid  The zone ID.
     * @param inv  The Invoice number.
     * @return ResponseEntity with the Sales Invoice details or an error message.
     */
    @GetMapping("/{zid}/{inv}")
    public ResponseEntity<?> getSalesData(@PathVariable int zid, @PathVariable String inv) {
        SalesHeaderDto dto = headerRepository.findHeaderWithCustomerName(zid, inv);

        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invoice not found with number: " + inv);
        }

        SalesHeader header = dto.getHeader();
        String xcus = dto.getXcus();
        String customerName = dto.getCustomerName();
        String address=dto.getXmadd();
        String phone=dto.getXphone();
        List<Object[]> detailsWithItems = detailRepository.findDetailsWithInvoice(zid, inv);

        List<DetailResponse> detailResponses = detailsWithItems.stream()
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
        response.setXcus(xcus);
        response.setXorg(customerName);
        response.setCusphone(phone);
        response.setAddress(address);
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setDetails(detailResponses);
        return ResponseEntity.ok(response);
    }

    /**
     * Confirms a Sales Invoice.
     *
     * @param confirmGrn The request body containing confirmation details.
     * @return The confirmed Sales Invoice.
     */
    @PostMapping("/confirm")
    public HeaderRequest confirmInvoice(@RequestBody ConfirmTrnDto confirmGrn) {
        int zid = confirmGrn.getZid();
        String zemail = confirmGrn.getZemail();
        String xgrnnum = confirmGrn.getXgrnnum();
        LocalDate xdate = confirmGrn.getXdate();
        String xwh = confirmGrn.getXwh();
        int len = confirmGrn.getLen();

        // Log the confirmation
        changeLogService.logChanges(
                CurrentUser.username(), // User ID
                "salesheader",
                xgrnnum,
                null, // No row for header
                null, // Old data is null for confirmation
                confirmGrn // New data
        );

        return salesService.confirm(zid, zemail, xgrnnum, xdate, xwh, len);
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam String type,
            @RequestParam(required = false) String status,
            Pageable pageable
    ) {
        Page<HeaderResponse> reportPage = salesService.generateReport(startDate, endDate, partyId, store,type, status, pageable);
        return ResponseEntity.ok(reportPage);
    }
}