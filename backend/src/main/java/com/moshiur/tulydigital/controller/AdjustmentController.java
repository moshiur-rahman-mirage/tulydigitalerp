package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.AdjustmentId;
import com.moshiur.tulydigital.model.Adjustment;
import com.moshiur.tulydigital.model.ApiError;
import com.moshiur.tulydigital.repository.AdjustmentRepository;
import com.moshiur.tulydigital.service.AdjustmentService;
import com.moshiur.tulydigital.service.ChangeLogService;
import com.moshiur.tulydigital.service.CommonService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/adjustment")
@RequiredArgsConstructor
public class AdjustmentController extends BaseController<Adjustment, AdjustmentId> {

    @Autowired
    private final AdjustmentService service;

    @Autowired
    private AdjustmentRepository repository;

    @Autowired
    private ChangeLogService changeLogService;

    @Override
    protected CommonService<Adjustment, AdjustmentId> getService() {
        return service;
    }

    /**
     * Creates a new Adjustment.
     *
     * @param dto The request containing Adjustment details.
     * @return ResponseEntity with the generated Adjustment number or an error message.
     */
    public ResponseEntity<?> createAdjustment(@RequestBody PayAndReceieveBalanceDto dto) {
        // Validate the request
        ResponseEntity<?> validationResponse = validateAdjustmentRequest(dto);
        if (validationResponse != null) {
            return validationResponse;
        }

        // Generate a unique transaction number
        String prefix = dto.getXtype().equals("Supplier") ? "SADJ" : "CADJ";
        String generatedKey = service.generateTransactionNumberWithYear("adjustment", "xtrnnumber", prefix, 6, true);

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

        // Return success response
        ApiResponse response = new ApiResponse(generatedKey, "Adjustment created successfully!");
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing Adjustment.
     *
     * @param dto The request containing updated Adjustment details.
     * @return ResponseEntity with the updated Adjustment number or an error message.
     */
    public ResponseEntity<?> updateAdjustment(@RequestBody PayAndReceieveBalanceDto dto) {
        try {
            // Validate the request
            ResponseEntity<?> validationResponse = validateAdjustmentRequest(dto);
            if (validationResponse != null) {
                return validationResponse;
            }

            // Retrieve the existing Adjustment
            String xtrnnumber = dto.getXtrnnumber();
            Adjustment existingAdjustment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);
            if (existingAdjustment == null) {
                return ResponseEntity.badRequest().body(new ApiError("Transaction number: " + xtrnnumber + " Not found!"));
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
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new ApiError("An error occurred while updating Adjustment."));
        }
    }

    /**
     * Creates or updates an Adjustment based on the presence of a transaction number.
     *
     * @param dto The request containing Adjustment details.
     * @return ResponseEntity with the Adjustment number or an error message.
     */
    @PostMapping()
    public ResponseEntity<?> createOrUpdate(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        if (xtrnnumber == null || xtrnnumber.isEmpty()) {
            return createAdjustment(dto);
        } else {
            return updateAdjustment(dto);
        }
    }

    /**
     * Retrieves filtered Adjustments.
     *
     * @param zid        The zone ID.
     * @param user       Optional user filter.
     * @param status     Optional status filter.
     * @param xwh        Optional warehouse filter.
     * @param fromDate   Optional start date filter.
     * @param toDate     Optional end date filter.
     * @param xcus       Optional customer filter.
     * @param xtype      The type of Adjustment (e.g., Supplier or Customer).
     * @param page       The page number.
     * @param size       The page size.
     * @param sortBy     The field to sort by.
     * @param ascending  Whether to sort in ascending order.
     * @return A page of filtered Adjustments.
     */
    @GetMapping("/by-filter/{zid}")
    public Page<PayAndReceieveBalanceDto> getFilteredAdjustments(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
            @RequestParam String xtype,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xtrnnumber") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalStatus = status.orElse("");
        String allUser = user.orElse("");
        String finalXwh = xwh.orElse("");
        String finalFromDate = fromDate.orElse("");
        String finalToDate = toDate.orElse("");
        String finalXcus = xcus.orElse("");

        return service.getAdjustmentByFilter(zid, allUser, finalStatus, finalXwh, finalFromDate, finalToDate, finalXcus, xtype, page, size, sortBy, ascending);
    }

    /**
     * Retrieves an Adjustment by its transaction number.
     *
     * @param zid        The zone ID.
     * @param xtrnnumber The transaction number.
     * @return ResponseEntity with the Adjustment data or an error message.
     */
    @GetMapping("/{zid}/{xtrnnumber}")
    public ResponseEntity<?> getAdjustment(@PathVariable int zid, @PathVariable String xtrnnumber) {
        Adjustment adjustment = repository.findByZidAndXtrnnumber(zid, xtrnnumber);

        if (adjustment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiError("No record found for zid: " + zid + " and adjustment: " + xtrnnumber));
        }

        // Map the Adjustment entity to a response DTO
        HeaderResponse response = mapAdjustmentToResponse(adjustment);
        return ResponseEntity.ok(response);
    }

    /**
     * Confirms an Adjustment.
     *
     * @param confirmTrn The confirmation request.
     * @return The confirmed Adjustment data.
     */
    @PostMapping("/confirm")
    public HeaderRequest confirm(@RequestBody ConfirmTrnDto confirmTrn) {
        int zid = confirmTrn.getZid();
        String zemail = confirmTrn.getZemail();
        String xtrnnum = confirmTrn.getXtrnxnum();

        return service.confirm(zid, zemail, xtrnnum);
    }

    /**
     * Validates the Adjustment request.
     *
     * @param dto The request containing Adjustment details.
     * @return ResponseEntity with an error message if validation fails, otherwise null.
     */
    private ResponseEntity<?> validateAdjustmentRequest(PayAndReceieveBalanceDto dto) {
        if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body(new ApiError("Please enter a valid amount!"));
        }
        if (dto.getXcus() == null || dto.getXcus().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiError("Please select a party!"));
        }
        return null;
    }

    /**
     * Creates an Adjustment entity from the DTO.
     *
     * @param dto          The request containing Adjustment details.
     * @param generatedKey The generated transaction number.
     * @return The created Adjustment entity.
     */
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

    /**
     * Maps an Adjustment entity to a response DTO.
     *
     * @param adjustment The Adjustment entity.
     * @return The mapped response DTO.
     */
    private HeaderResponse mapAdjustmentToResponse(Adjustment adjustment) {
        HeaderResponse response = new HeaderResponse();
        response.setXinvoicenumber(adjustment.getXtrnnumber());
        response.setXref(adjustment.getXref());
        response.setXcus(adjustment.getXcus());
        response.setXlineamt(adjustment.getXlineamt());
        response.setXorg(adjustment.getXcus());
        response.setXadjtype(adjustment.getXadjtype());
        response.setXnote(adjustment.getXnote());
        response.setXwh(adjustment.getXwh());
        response.setZid(adjustment.getZid());
        response.setXdate(adjustment.getXdate());
        return response;
    }
}