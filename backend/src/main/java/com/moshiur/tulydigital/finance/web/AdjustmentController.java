package com.moshiur.tulydigital.finance.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.finance.domain.Adjustment;
import com.moshiur.tulydigital.finance.domain.AdjustmentId;
import com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.finance.service.AdjustmentService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.shared.web.DateParams;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/adjustment")
public class AdjustmentController extends BaseController<Adjustment, AdjustmentId> {

    private final AdjustmentService service;

    public AdjustmentController(AdjustmentService service) {
        this.service = service;
    }

    @Override
    protected CommonService<Adjustment, AdjustmentId> getService() {
        return service;
    }

    /**
     * Creates the adjustment when no transaction number is given, otherwise updates it.
     *
     * <p>The create response keeps its historical shape, a serialized {@code ResponseEntity}
     * ({@code {"body": {"transactionKey", "message"}, "statusCode": "CREATED", ...}}), because the
     * adjustment screens read {@code response.data.body.transactionKey}.
     */
    @PostMapping()
    public ResponseEntity<?> createOrUpdate(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        if (xtrnnumber == null || xtrnnumber.isEmpty()) {
            ApiResponse created = new ApiResponse(service.createAdjustment(dto), "Adjustment created successfully!");
            return ResponseEntity.ok(new ResponseEntity<>(created, HttpStatus.CREATED));
        }
        return ResponseEntity.ok(new ApiResponse(service.updateAdjustment(dto), "Adjustment updated successfully!"));
    }

    @GetMapping("/by-filter/{xtype}")
    public Page<PayAndReceieveBalanceDto> getFilteredAdjustments(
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
        return service.getAdjustmentByFilter(CurrentUser.zid(), user.orElse(""), status.orElse(""), xwh.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"), xcus.orElse(""),
                xtype, page, size, sortBy, ascending);
    }

    @GetMapping("/{xtrnnumber}")
    public ResponseEntity<HeaderResponse> getAdjustment(@PathVariable String xtrnnumber) {
        return ResponseEntity.ok(service.getAdjustment(CurrentUser.zid(), xtrnnumber));
    }

    @PostMapping("/confirm")
    public HeaderRequest confirm(@RequestBody ConfirmTrnDto confirmTrn) {
        return service.confirm(CurrentUser.zid(), confirmTrn.getZemail(), confirmTrn.getXtrnxnum());
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String status,
            @RequestParam String type,
            Pageable pageable) {
        return ResponseEntity.ok(service.generateReport(CurrentUser.zid(), startDate, endDate, partyId, store, status, type, pageable));
    }
}
