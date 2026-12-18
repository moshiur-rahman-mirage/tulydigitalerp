package com.moshiur.tulydigital.finance.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.finance.domain.PaymentAndCollection;
import com.moshiur.tulydigital.finance.domain.PaymentAndCollectionId;
import com.moshiur.tulydigital.finance.repository.PaymentAndCollectionRepository;
import com.moshiur.tulydigital.finance.service.PaymentAndCollectionService;

import lombok.RequiredArgsConstructor;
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

@RestController
@RequestMapping("/api/paymentandcollection")
@RequiredArgsConstructor
public class PaymentAndCollectionController extends BaseController<PaymentAndCollection, PaymentAndCollectionId> {

    private static final Logger log = LoggerFactory.getLogger(PaymentAndCollectionController.class);


    private final PaymentAndCollectionService service;


    private final PaymentAndCollectionRepository repository;


    private final ChangeLogService changeLogService;

    @Override
    protected CommonService<PaymentAndCollection, PaymentAndCollectionId> getService() {
        return service;
    }

    /**
     * Creates a new Payment or Collection record.
     *
     * @param dto The request body containing Payment/Collection details.
     * @return ResponseEntity with the generated transaction number or an error message.
     */
    public ResponseEntity<?> createPaymentOrCollection(@RequestBody PayAndReceieveBalanceDto dto) {
        // Validate the transaction type and set the prefix
        String prefix = "";
        if (dto.getXtype().equals("Payment")) {
            prefix = "PM--";
        } else if (dto.getXtype().equals("Collection")) {
            prefix = "COL-";
        }

        // Validate the amount
        if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body(new ApiResponse(dto.getXtrnnumber(),"Please enter a valid amount!"));
        }

        // Generate a unique transaction number
        String generatedKey = service.generateTransactionNumberWithYear("paymentandcollection", "xtrnnumber", prefix, 6, true);
        

        // Create and save the Payment/Collection record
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

        // Log the creation of the record
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "paymentandcollection",
                generatedKey,
                null,
                null,
                collection // New data (entity)
        );

        // Return the response
       ApiResponse response = new ApiResponse(generatedKey, "Created successfully!");
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing Payment or Collection record.
     *
     * @param dto The request body containing updated Payment/Collection details.
     * @return ResponseEntity with the transaction number or an error message.
     */
    public ResponseEntity<?> updatePaymentAndCollection(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        try {


            // Validate the transaction number
            if (xtrnnumber == null || xtrnnumber.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(xtrnnumber,"Transaction number is required for update."));
            }

            // Fetch the existing record
            PaymentAndCollection existingPayment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);
            if (existingPayment == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(xtrnnumber,"Transaction number: " + xtrnnumber + " Not found!"));
            }

            // Validate the amount
            if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
                return ResponseEntity.badRequest().body(new ApiResponse(xtrnnumber,"Please enter a valid amount!"));
            }

            // Create a new entity object from the DTO
            PaymentAndCollection updatedPayment = new PaymentAndCollection();
            updatedPayment.setZid(dto.getZid());
            updatedPayment.setXtrnnumber(dto.getXtrnnumber());
            updatedPayment.setXcus(dto.getXcus());
            updatedPayment.setXwh(dto.getXwh());
            updatedPayment.setXlineamt(dto.getXlineamt());
            updatedPayment.setXdate(dto.getXdate());
            updatedPayment.setXstatus(existingPayment.getXstatus()); // Preserve existing status
            updatedPayment.setXstatusap(existingPayment.getXstatusap()); // Preserve existing status
            updatedPayment.setXnote(dto.getXnote());
            updatedPayment.setXref(dto.getXref());
            updatedPayment.setXtype(dto.getXtype());

            // Log the old data before updating
            changeLogService.logChanges(
                    "current_user", // Replace with actual user ID
                    "paymentandcollection",
                    xtrnnumber,
                    null, // No row for header
                    existingPayment, // Old data (entity)
                    updatedPayment // New data (entity)
            );

            // Update the record
            repository.save(updatedPayment);

            // Return the response
           ApiResponse response = new  ApiResponse(xtrnnumber, "Updated successfully!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to save payment/collection {}", xtrnnumber, e);
            return ResponseEntity.internalServerError().body(new ApiResponse(xtrnnumber,"An error occurred while updating PaymentAndCollection."));
        }
    }

    /**
     * Creates or updates a Payment or Collection record based on the presence of a transaction number.
     *
     * @param headerRequest The request body containing Payment/Collection details.
     * @return ResponseEntity with the transaction number or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody PayAndReceieveBalanceDto headerRequest) {
        String grnNumber = headerRequest.getXtrnnumber();
        if (grnNumber == null || grnNumber.isEmpty()) {
            return createPaymentOrCollection(headerRequest);
        } else {
            return updatePaymentAndCollection(headerRequest);
        }
    }

    /**
     * Retrieves a paginated list of filtered Payment/Collection records.
     *
     * @param zid       The zone ID.
     * @param user      Optional user filter.
     * @param status    Optional status filter.
     * @param xwh       Optional warehouse filter.
     * @param fromDate  Optional start date filter.
     * @param toDate    Optional end date filter.
     * @param xcus      Optional customer filter.
     * @param xtype     The transaction type (Payment or Collection).
     * @param page      The page number (default: 0).
     * @param size      The page size (default: 10).
     * @param sortBy    The field to sort by (default: "xtrnnumber").
     * @param ascending Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Payment/Collection records.
     */
    @GetMapping("/by-filter/{zid}/{xtype}")
    public Page<PayAndReceieveBalanceDto> getFilteredPaymentCollection(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
            @PathVariable String xtype,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xtrnnumber") String sortBy,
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
        return service.getPaymentCollectionByFilter(zid, allUser, finalStatus, finalXwh, finalFromDate, finalToDate, finalXcus, xtype, page, size, sortBy, ascending);
    }

    /**
     * Retrieves a specific Payment/Collection record by transaction number.
     *
     * @param zid        The zone ID.
     * @param xtrnnumber The transaction number.
     * @return ResponseEntity with the Payment/Collection record or an error message.
     */
    @GetMapping("/{zid}/{xtrnnumber}")
    public ResponseEntity<?> getCollection(@PathVariable int zid, @PathVariable String xtrnnumber) {
        PaymentAndCollection paymentAndCollection = repository.findByZidAndXtrnnumber(zid, xtrnnumber);

        if (paymentAndCollection == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(xtrnnumber,"No record found for zid: " + zid + " and collection: " + xtrnnumber));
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

        return ResponseEntity.ok(response);
    }

    /**
     * Confirms a Payment/Collection transaction.
     *
     * @param confirmTrn The request body containing confirmation details.
     * @return The confirmed transaction details.
     */
    @PostMapping("/confirm")
    public HeaderRequest confirm(@RequestBody ConfirmTrnDto confirmTrn) {
        int zid = confirmTrn.getZid();
        String zemail = confirmTrn.getZemail();
        String xtrnnum = confirmTrn.getXtrnxnum();
        LocalDate xdate = confirmTrn.getXdate();
        String xwh = confirmTrn.getXwh();
        int len = confirmTrn.getLen();

        // Log the confirmation
        changeLogService.logChanges(
                "current_user", // User ID
                "paymentandcollection",
                xtrnnum,
                null, // No row for header
                null, // Old data is null for confirmation
                confirmTrn // New data
        );

        return service.confirm(zid, zemail, xtrnnum, xdate, xwh, len);
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String status,
            @RequestParam String type,
            Pageable pageable
    ) {
        Page<HeaderResponse> reportPage = service.generateReport(startDate, endDate, partyId, store, status,type, pageable);
        return ResponseEntity.ok(reportPage);
    }


}