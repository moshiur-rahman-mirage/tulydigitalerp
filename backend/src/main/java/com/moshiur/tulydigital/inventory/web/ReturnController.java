package com.moshiur.tulydigital.inventory.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import com.moshiur.tulydigital.inventory.domain.ReturnDetail;
import com.moshiur.tulydigital.inventory.repository.ReturnDetailRepository;
import com.moshiur.tulydigital.inventory.domain.ReturnHeaderId;
import com.moshiur.tulydigital.inventory.repository.ReturnHeaderRepository;
import com.moshiur.tulydigital.inventory.service.ReturnService;
import com.moshiur.tulydigital.inventory.domain.Returnheader;
import com.moshiur.tulydigital.shared.security.CurrentUser;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/return")
public class ReturnController extends BaseController<Returnheader, ReturnHeaderId> {

    private static final Logger log = LoggerFactory.getLogger(ReturnController.class);


    private final ReturnHeaderRepository returnHeaderRepository;


    private final ReturnService service;


    private final ReturnDetailRepository returnDetailRepository;




    private final ChangeLogService changeLogService;

    public ReturnController(ReturnHeaderRepository returnHeaderRepository, ReturnService service, ReturnDetailRepository returnDetailRepository, ChangeLogService changeLogService) {
        this.returnHeaderRepository = returnHeaderRepository;
        this.service = service;
        this.returnDetailRepository = returnDetailRepository;
        this.changeLogService = changeLogService;
    }

    /**
     * Creates a new Return.
     *
     * @param headerRequest The request body containing Return details.
     * @return ResponseEntity with the generated Return number or an error message.
     */
    public ResponseEntity<String> createReturn(@RequestBody HeaderRequest headerRequest) {
        // Validate for duplicate items in the request
        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : headerRequest.getItems()) {
            if (!itemSet.add(item.getXitem())) {
                return ResponseEntity.badRequest().body("Item " + item.getXitem() + " is duplicated in the Return request.");
            }
        }

        // Generate a unique Return number
        String generatedKey = service.generateTransactionNumber("returnheader", "xtrnxnum", "RTN-", 6);

        // Create and save the Return header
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

        // Log the creation of the Return header
        changeLogService.logChanges(
                CurrentUser.username(), // Replace with actual user ID
                "returnheader",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                header
        );

        // Create and save the Return details
        int rowNumber = 1;
        for (DetailItemRequest item : headerRequest.getItems()) {
            ReturnDetail detail = new ReturnDetail();
            detail.setXtrnxnum(generatedKey);
            detail.setZid(header.getZid());
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
            returnDetailRepository.save(detail);

            // Log the creation of each Return detail
            changeLogService.logChanges(
                    CurrentUser.username(), // Replace with actual user ID
                    "returndetail",
                    generatedKey,
                    rowNumber+"", // Row number for detail
                    null, // Old data is null for POST
                    detail
            );
        }

        return ResponseEntity.ok(generatedKey);
    }

    /**
     * Updates an existing Return.
     *
     * @param headerRequest The request body containing updated Return details.
     * @return ResponseEntity with the Return number or an error message.
     */
    public ResponseEntity<String> updateReturn(@RequestBody HeaderRequest headerRequest) {
        try {
            String rtnNumber = headerRequest.getXtrnxnum();

            // Validate the Return number
            if (rtnNumber == null || rtnNumber.isEmpty()) {
                throw new IllegalArgumentException("Return number is required for update.");
            }

            // Validate for duplicate items in the request
            Set<String> itemSet = new HashSet<>();
            for (DetailItemRequest item : headerRequest.getItems()) {
                if (!itemSet.add(item.getXitem())) {
                    throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the Return request.");
                }
            }

            // Fetch the existing Return header
            Returnheader existingHeader = returnHeaderRepository.findHeaderByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
            if (existingHeader == null) {
                throw new IllegalArgumentException("Return not found.");
            }

            // Log the old data before updating
            changeLogService.logChanges(
                    CurrentUser.username(), // Replace with actual user ID
                    "returnheader",
                    rtnNumber,
                    null, // No row for header
                    existingHeader, // Old data
                    headerRequest // New data
            );

            // Update the Return header
            existingHeader.setXref(headerRequest.getXref());
            existingHeader.setXnote(headerRequest.getXnote());
            existingHeader.setXwh(headerRequest.getXwh());
            existingHeader.setXcus(headerRequest.getXcus());
            existingHeader.setXdate(headerRequest.getXdate());
            returnHeaderRepository.save(existingHeader);

            // Fetch existing Return details
            List<ReturnDetail> existingDetails = returnDetailRepository.findByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
            Map<String, ReturnDetail> existingDetailMap = existingDetails.stream()
                    .collect(Collectors.toMap(ReturnDetail::getXitem, detail -> detail));

            // Process items from the request
            int maxRowNumber = existingDetails.stream()
                    .mapToInt(ReturnDetail::getXrow)
                    .max()
                    .orElse(0);

            Set<String> requestItems = headerRequest.getItems().stream()
                    .map(DetailItemRequest::getXitem)
                    .collect(Collectors.toSet());

            for (DetailItemRequest item : headerRequest.getItems()) {
                ReturnDetail detail = existingDetailMap.get(item.getXitem());

                if (detail != null) {
                    // Update existing item
                    detail.setXqty(item.getXqty());
                    detail.setXrate(item.getXrate());
                    detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    returnDetailRepository.save(detail);

                    // Log the update of each Return detail
                    changeLogService.logChanges(
                            CurrentUser.username(), // Replace with actual user ID
                            "returndetail",
                            rtnNumber,
                            detail.getXrow()+"", // Row number for detail
                            detail, // Old data
                            item // New data
                    );
                } else {
                    // Add new item
                    ReturnDetail newDetail = new ReturnDetail();
                    newDetail.setXtrnxnum(rtnNumber);
                    newDetail.setZid(existingHeader.getZid());
                    newDetail.setXrow(++maxRowNumber);
                    newDetail.setXitem(item.getXitem());
                    newDetail.setXqty(item.getXqty());
                    newDetail.setXrate(item.getXrate());
                    newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    returnDetailRepository.save(newDetail);

                    // Log the creation of each new Return detail
                    changeLogService.logChanges(
                            CurrentUser.username(), // Replace with actual user ID
                            "returndetail",
                            rtnNumber,
                            newDetail.getXrow()+"", // Row number for detail
                            null, // Old data is null for POST
                            newDetail
                    );
                }
            }

            // Delete items not present in the request
            for (ReturnDetail existingDetail : existingDetails) {
                if (!requestItems.contains(existingDetail.getXitem())) {
                    returnDetailRepository.delete(existingDetail);

                    // Log the deletion of each Return detail
                    changeLogService.logChanges(
                            CurrentUser.username(), // Replace with actual user ID
                            "returndetail",
                            rtnNumber,
                            existingDetail.getXrow()+"", // Row number for detail
                            existingDetail, // Old data
                            null // New data is null for DELETE
                    );
                }
            }

            return ResponseEntity.ok(rtnNumber);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("An error occurred while updating Return " + headerRequest.getXtrnxnum() + ".", ex);
        }
    }

    /**
     * Creates or updates a Return based on the presence of a Return number.
     *
     * @param headerRequest The request body containing Return details.
     * @return ResponseEntity with the Return number or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody HeaderRequest headerRequest) {
        String returnNumber = headerRequest.getXtrnxnum();
        if (returnNumber == null || returnNumber.isEmpty()) {
            return createReturn(headerRequest);
        } else {
            return updateReturn(headerRequest);
        }
    }

    /**
     * Retrieves a specific Return by its number.
     *
     * @param zid       The zone ID.
     * @param rtnNumber The Return number.
     * @return ResponseEntity with the Return details or an error message.
     */
    @GetMapping("/{zid}/{rtnNumber}")
    public ResponseEntity<?> getGrnData(@PathVariable int zid, @PathVariable String rtnNumber) {
        HeaderCusDTO dto = returnHeaderRepository.findHeaderWithCustomerName(zid, rtnNumber);

        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Return not found with number: " + rtnNumber);
        }

        Returnheader header = dto.getReturnHeader();
        String supName = dto.getSupplierName();

        List<Object[]> detailsWithItems = returnDetailRepository.findDetailsWithItem(zid, rtnNumber);

        List<DetailResponse> detailResponses = detailsWithItems.stream()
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

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a paginated list of filtered Returns.
     *
     * @param zid        The zone ID.
     * @param user       Optional user filter.
     * @param superior   Optional superior filter.
     * @param status     Optional status filter.
     * @param xwh        Optional warehouse filter.
     * @param fromDate   Optional start date filter.
     * @param toDate     Optional end date filter.
     * @param xcus       Optional customer filter.
     * @param page       The page number (default: 0).
     * @param size       The page size (default: 10).
     * @param sortBy     The field to sort by (default: "xtrnxnum").
     * @param ascending  Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Returns.
     */
    @GetMapping("/filteredReturnList/{zid}")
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
            @RequestParam(defaultValue = "xtrnxnum") String sortBy,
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

        return service.getAllFilteredReturn(zid, allUser, finalSuperior, finalStatus, finalXwh, finalFromDate, finalToDate, finalXcus, page, size, sortBy, ascending);
    }

    /**
     * Confirms a Return.
     *
     * @param confirmTrn The request body containing confirmation details.
     * @return ResponseEntity with the confirmed Return or an error message.
     */
    @PostMapping("/confirmReturn")
    public ResponseEntity<?> confirmReturn(@RequestBody ConfirmTrnDto confirmTrn) {
        int zid = confirmTrn.getZid();
        String zemail = confirmTrn.getZemail();
        String trnnum = confirmTrn.getXtrnxnum();
        LocalDate xdate = confirmTrn.getXdate();
        String xwh = confirmTrn.getXwh();
        int len = confirmTrn.getLen();

        try {
            // Confirm the Return
            Returnheader returnHeader = service.confirmReturn(zid, zemail, trnnum, xdate, xwh, len);

            // Log the confirmation
            changeLogService.logChanges(
                    CurrentUser.username(), // User ID
                    "returnheader",
                    trnnum,
                    null, // No row for header
                    null, // Old data is null for confirmation
                    returnHeader
            );

            return ResponseEntity.ok(returnHeader);
        } catch (Exception e) {
            log.warn("Failed to confirm return {}: {}", trnnum, e.toString());

            String fullErrorMessage = e.getMessage();
            String specificErrorMessage = extractErrorMessageUpToDelimiter(fullErrorMessage, "END_ERROR");
            ApiResponse apiResponse = new ApiResponse(trnnum,specificErrorMessage);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
        }
    }

    /**
     * Extracts a specific error message from a full error message.
     *
     * @param fullErrorMessage The full error message.
     * @param delimiter        The delimiter to extract the message up to.
     * @return The extracted error message.
     */
    private String extractErrorMessageUpToDelimiter(String fullErrorMessage, String delimiter) {
        String prefix = "Raised Exception: ";
        if (fullErrorMessage != null && fullErrorMessage.contains(delimiter)) {
            return fullErrorMessage.substring(fullErrorMessage.indexOf(prefix) + prefix.length(), fullErrorMessage.indexOf(delimiter)).trim();
        }
        return fullErrorMessage; // Fallback to the full message if the delimiter is not found
    }

    @Override
    protected CommonService<Returnheader, ReturnHeaderId> getService() {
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
}