package com.moshiur.tulydigital.inventory.web;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.DetailItemRequest;
import com.moshiur.tulydigital.shared.dto.DetailResponse;
import com.moshiur.tulydigital.inventory.dto.HeaderCusDTO;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.MasterDataLookup;
import com.moshiur.tulydigital.inventory.repository.ReceiveDetailRepository;
import com.moshiur.tulydigital.inventory.domain.ReceiveHeaderId;
import com.moshiur.tulydigital.inventory.repository.ReceiveRepository;
import com.moshiur.tulydigital.inventory.service.ReceiveService;
import com.moshiur.tulydigital.inventory.domain.Receivedetail;
import com.moshiur.tulydigital.inventory.domain.Receiveheader;
import com.moshiur.tulydigital.shared.security.CurrentUser;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/receive")
public class ReceiveController extends BaseController<Receiveheader, ReceiveHeaderId> {


    private final ReceiveRepository pogrnheaderRepository;


    private final ReceiveService service;


    private final ChangeLogService changeLogService;


    private final ReceiveDetailRepository receiveDetailRepository;


    private final MasterDataLookup masterData;

    public ReceiveController(ReceiveRepository pogrnheaderRepository, ReceiveService service, ChangeLogService changeLogService, ReceiveDetailRepository receiveDetailRepository, MasterDataLookup masterData) {
        this.pogrnheaderRepository = pogrnheaderRepository;
        this.service = service;
        this.changeLogService = changeLogService;
        this.receiveDetailRepository = receiveDetailRepository;
        this.masterData = masterData;
    }


    public ResponseEntity<?> createGrn(@RequestBody HeaderRequest headerRequest) {

        if (headerRequest.getXwh() == null || headerRequest.getXwh().isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse(headerRequest.getXgrnnum(),"Please select store!"));
        }

        if (hasDuplicateItems(headerRequest.getItems())) {
            return ResponseEntity.badRequest().body(new ApiResponse(headerRequest.getXgrnnum(),"Duplicate items found in the GRN request."));
        }
        ResponseEntity<?> validationResponse = validateGrnItems(headerRequest.getItems(), headerRequest.getZid());

        if (validationResponse.getStatusCode().isError()) {
            return validationResponse;
        }


        // Generate GRN number
        String generatedKey = service.generateTransactionNumber("receiveheader", "xgrnnum", "GRN-", 6);

        // Create and save the GRN header
        Receiveheader header = createAndSaveHeader(headerRequest, generatedKey);

        // Save and log details
        saveAndLogDetails(headerRequest.getItems(), header, generatedKey);

        return ResponseEntity.ok(generatedKey);
    }

    /**
     * Creates or updates a GRN based on the presence of a GRN number.
     *
     * @param headerRequest The request containing GRN header and details.
     * @return ResponseEntity with the GRN number or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody HeaderRequest headerRequest) {
        String grnNumber = headerRequest.getXgrnnum();
        if (grnNumber == null || grnNumber.isEmpty()) {
            return createGrn(headerRequest);
        } else {
            return updateGrn(headerRequest);
        }
    }

    /**
     * Updates an existing GRN.
     *
     * @param headerRequest The request containing updated GRN header and details.
     * @return ResponseEntity with the GRN number or an error message.
     */
    public ResponseEntity<?> updateGrn(@RequestBody HeaderRequest headerRequest) {
        String grnNumber = headerRequest.getXgrnnum();
        try {

            if (grnNumber == null || grnNumber.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(grnNumber,"GRN number is required for update."));
            }

            if (headerRequest.getXwh() == null || headerRequest.getXwh().isEmpty()) {
                return ResponseEntity.status(400).body(new ApiResponse(grnNumber,"Please select store!"));
            }

            // Validate for duplicate items in the request
            if (hasDuplicateItems(headerRequest.getItems())) {
                return ResponseEntity.badRequest().body(new ApiResponse(grnNumber,"Duplicate items found in the GRN request."));
            }
            ResponseEntity<?> validationResponse = validateGrnItems(headerRequest.getItems(), headerRequest.getZid());

            if (validationResponse.getStatusCode().isError()) {
                return validationResponse;
            }
            // Retrieve the existing GRN header
            Receiveheader existingHeader = pogrnheaderRepository.findHeaderByZidAndXgrnnum(headerRequest.getZid(), grnNumber);
            if (existingHeader == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(grnNumber,"GRN not found."));
            }

            // Update header fields
            updateHeaderFields(existingHeader, headerRequest);
            pogrnheaderRepository.save(existingHeader);

            // Log changes for the header
            changeLogService.logChanges(
                    CurrentUser.username(), // Current user
                    "receiveheader",
                    grnNumber,
                    null, // No row for header
                    existingHeader, // Old data
                    headerRequest // New data
            );

            // Retrieve existing details for the GRN
            List<Receivedetail> existingDetails = receiveDetailRepository.findByZidAndXgrnnum(headerRequest.getZid(), grnNumber);
            Map<String, Receivedetail> existingDetailMap = existingDetails.stream()
                    .collect(Collectors.toMap(Receivedetail::getXitem, detail -> detail));

            // Process items from the request
            int maxRowNumber = existingDetails.stream()
                    .mapToInt(Receivedetail::getXrow)
                    .max()
                    .orElse(0);

            Set<String> requestItems = headerRequest.getItems().stream()
                    .map(DetailItemRequest::getXitem)
                    .collect(Collectors.toSet());

            for (DetailItemRequest item : headerRequest.getItems()) {
                Receivedetail detail = existingDetailMap.get(item.getXitem());

                if (detail != null) {
                    // Update existing item
                    updateDetailFields(detail, item);
                    receiveDetailRepository.save(detail);

                    // Log changes for the detail
                    changeLogService.logChanges(
                            CurrentUser.username(), // Current user
                            "receivedetail",
                            grnNumber,
                            detail.getXrow() + " ",
                            detail, // Old data
                            item // New data
                    );
                } else {
                    // Add new item
                    Receivedetail newDetail = createDetail(item, existingHeader, ++maxRowNumber, grnNumber);
                    receiveDetailRepository.save(newDetail);

                    // Log changes for the new detail
                    changeLogService.logChanges(
                            CurrentUser.username(), // Current user
                            "receivedetail",
                            grnNumber,
                            newDetail.getXrow() + " ",
                            null, // Old data is null for new items
                            newDetail
                    );
                }
            }

            deleteUnusedDetails(existingDetails, requestItems);

            return ResponseEntity.ok(grnNumber);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(new ApiResponse(grnNumber,"An error occurred while updating GRN."));
        }
    }

    /**
     * Checks for duplicate items in the request.
     *
     * @param items The list of items to check.
     * @return True if duplicates are found, otherwise false.
     */
    private boolean hasDuplicateItems(List<DetailItemRequest> items) {
        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates and saves the GRN header.
     *
     * @param headerRequest The request containing GRN header data.
     * @param generatedKey  The generated GRN number.
     * @return The saved Receiveheader object.
     */
    private Receiveheader createAndSaveHeader(HeaderRequest headerRequest, String generatedKey) {
        Receiveheader header = new Receiveheader();
        header.setXstatusgrn("Open");
        header.setXref(headerRequest.getXref());
        header.setXnote(headerRequest.getXnote());
        header.setXwh(headerRequest.getXwh());
        header.setZid(headerRequest.getZid());
        header.setXgrnnum(generatedKey);
        header.setXcus(headerRequest.getXcus());
        header.setXdate(headerRequest.getXdate());
        pogrnheaderRepository.save(header);

        // Log changes for the header
        changeLogService.logChanges(
                CurrentUser.username(), // Current user
                "receiveheader",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                header
        );

        return header;
    }

    /**
     * Saves and logs GRN details.
     *
     * @param items        The list of items to save.
     * @param header       The GRN header.
     * @param generatedKey The generated GRN number.
     */
    private void saveAndLogDetails(List<DetailItemRequest> items, Receiveheader header, String generatedKey) {
        int rowNumber = 1;
        for (DetailItemRequest item : items) {
            Receivedetail detail = createDetail(item, header, rowNumber++, generatedKey);
            receiveDetailRepository.save(detail);

            // Log changes for the detail
            changeLogService.logChanges(
                    CurrentUser.username(), // Current user
                    "receivedetail",
                    generatedKey,
                    detail.getXrow() + " ",
                    null, // Old data is null for POST
                    detail
            );
        }
    }

    /**
     * Creates a new Receivedetail object.
     *
     * @param item         The item data.
     * @param header       The GRN header.
     * @param rowNumber    The row number.
     * @param generatedKey The generated GRN number.
     * @return The created Receivedetail object.
     */
    private Receivedetail createDetail(DetailItemRequest item, Receiveheader header, int rowNumber, String generatedKey) {
        Receivedetail detail = new Receivedetail();
        detail.setXgrnnum(generatedKey);
        detail.setZid(header.getZid());
        detail.setXrow(rowNumber);
        detail.setXitem(item.getXitem());
        detail.setXqtygrn(item.getXqtygrn());
        detail.setXrate(item.getXrate());
        detail.setXrategrn(item.getXrate());
        detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
        return detail;
    }

    /**
     * Updates the fields of an existing GRN header.
     *
     * @param header        The existing GRN header.
     * @param headerRequest The request containing updated data.
     */
    private void updateHeaderFields(Receiveheader header, HeaderRequest headerRequest) {
        header.setXref(headerRequest.getXref());
        header.setXnote(headerRequest.getXnote());
        header.setXwh(headerRequest.getXwh());
        header.setXcus(headerRequest.getXcus());
        header.setXdate(headerRequest.getXdate());
    }

    /**
     * Updates the fields of an existing Receivedetail object.
     *
     * @param detail The existing Receivedetail object.
     * @param item   The item data.
     */
    private void updateDetailFields(Receivedetail detail, DetailItemRequest item) {
        detail.setXqtygrn(item.getXqtygrn());
        detail.setXrate(item.getXrate());
        detail.setXrategrn(item.getXrate());
        detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
    }

    /**
     * Deletes unused details from the database.
     *
     * @param existingDetails The list of existing details.
     * @param requestItems    The set of items in the request.
     */
    private void deleteUnusedDetails(List<Receivedetail> existingDetails, Set<String> requestItems) {
        for (Receivedetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                receiveDetailRepository.delete(existingDetail);
            }
        }
    }

    /**
     * Retrieves GRN data by GRN number.
     *
     * @param zid       The zone ID.
     * @param grnNumber The GRN number.
     * @return ResponseEntity with the GRN data or an error message.
     */
    @GetMapping("/{zid}/{grnNumber}")
    public ResponseEntity<?> getGrnData(@PathVariable int zid, @PathVariable String grnNumber) {
        // Fetch the GRN header
        HeaderCusDTO dto = pogrnheaderRepository.findHeaderWithCustomerName(zid, grnNumber);

        if (dto == null) {
            return ResponseEntity.badRequest().body(new ApiResponse(grnNumber,"GRN not found with number: " + grnNumber));
        }

        Receiveheader header = dto.getHeader();
        String supName = dto.getSupplierName();

        // Fetch GRN details with associated item data
        List<Object[]> detailsWithItems = receiveDetailRepository.findDetailsWithItem(zid, grnNumber);

        // Map the results to a response structure
        List<DetailResponse> detailResponses = detailsWithItems.stream()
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

        // Build the response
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
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves filtered GRN data.
     *
     * @param zid        The zone ID.
     * @param user       Optional user filter.
     * @param superior   Optional superior filter.
     * @param status     Optional status filter.
     * @param xwh        Optional warehouse filter.
     * @param fromDate   Optional start date filter.
     * @param toDate     Optional end date filter.
     * @param xcus       Optional customer filter.
     * @param page       The page number.
     * @param size       The page size.
     * @param sortBy     The field to sort by.
     * @param ascending  Whether to sort in ascending order.
     * @return A page of filtered GRN data.
     */
    @GetMapping("/by-filter/{zid}")
    public Page<HeaderXcusDto> getFilteredGrn(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> superior,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xgrnnum") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalSuperior = superior.orElse("");
        String finalStatus = status.orElse("");
        String allUser = user.orElse("");
        String finalXwh = xwh.orElse("");

        String finalXcus = xcus.orElse("");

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


        return service.getGrnByFilter(zid, allUser, finalSuperior, finalStatus, finalXwh, finalFromDate, finalToDate, finalXcus, page, size, sortBy, ascending);
    }

    /**
     * Confirms a GRN.
     *
     * @param confirmGrn The confirmation request.
     * @return The confirmed GRN data.
     */
    @PostMapping("/confirmGRN")
    public ResponseEntity<?> confirmGRN(@RequestBody ConfirmTrnDto confirmGrn) {
        int zid = confirmGrn.getZid();
        String zemail = confirmGrn.getZemail();
        String xgrnnum = confirmGrn.getXgrnnum();
        LocalDate xdate = confirmGrn.getXdate();
        String xwh = confirmGrn.getXwh();
        int len = confirmGrn.getLen();
        try {
            HeaderRequest result = service.confirmGRN(zid, zemail, xgrnnum, xdate, xwh, len);
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(new ApiResponse(xgrnnum,"An error occurred while confirming GRN."));
        }
    }

    @Override
    protected CommonService<Receiveheader, ReceiveHeaderId> getService() {
        return service;
    }









    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String status,
            Pageable pageable
    ) {
        Page<HeaderResponse> reportPage = service.generateReport(startDate, endDate, partyId, store, status, pageable);
        return ResponseEntity.ok(reportPage);
    }




    private ResponseEntity<?> validateGrnItems(List<DetailItemRequest> items, int zid) {
        if (items == null || items.isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse("","No items provided in the GRN request."));
        }

        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : items) {

            boolean itemExists = masterData.productExists(zid, item.getXitem());
            if (!itemExists) {
                return ResponseEntity.status(400).body(new ApiResponse("","Item " + item.getXitem() + " does not exist in the product master."));
            }else {

                Product product = masterData.findProduct(zid, item.getXitem());
                String productName = product.getXdesc();
                if (!itemSet.add(item.getXitem())) {
                    return ResponseEntity.status(400).body(new ApiResponse("","Item " + productName + " is duplicated in the GRN request."));
                }

                if (item.getXqtygrn() == null || item.getXqtygrn().compareTo(BigDecimal.ZERO) <= 0) {
                    return ResponseEntity.status(400).body(new ApiResponse("","Item quantity for " + productName + " cannot be less than or equal to 0."));
                }
                if (item.getXrate() == null || item.getXrate().compareTo(BigDecimal.ZERO) < 0) {
                    return ResponseEntity.status(400).body(new ApiResponse("","Item rate for " + productName + " cannot be less than or equal to 0."));
                }
            }
        }

        return ResponseEntity.ok().build();
    }

}