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
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
        ResponseEntity<?> response= service.createAdjustment(dto);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing Adjustment.
     *
     * @param dto The request containing updated Adjustment details.
     * @return ResponseEntity with the updated Adjustment number or an error message.
     */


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


    public ResponseEntity<?> updateAdjustment(@RequestBody PayAndReceieveBalanceDto dto){
        ResponseEntity<?> response= service.updateAdjustment(dto);
        return response;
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
    @GetMapping("/by-filter/{zid}/{xtype}")
    public Page<PayAndReceieveBalanceDto> getFilteredAdjustments(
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
     * Creates an Adjustment entity from the DTO.
     *
     * @param dto          The request containing Adjustment details.
     * @param generatedKey The generated transaction number.
     * @return The created Adjustment entity.
     */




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