package com.moshiur.tulydigital.inventory.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.inventory.domain.ReceiveHeaderId;
import com.moshiur.tulydigital.inventory.domain.Receiveheader;
import com.moshiur.tulydigital.inventory.service.ReceiveService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.shared.web.DateParams;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/receive")
public class ReceiveController extends BaseController<Receiveheader, ReceiveHeaderId> {

    private final ReceiveService service;

    public ReceiveController(ReceiveService service) {
        this.service = service;
    }

    @Override
    protected CommonService<Receiveheader, ReceiveHeaderId> getService() {
        return service;
    }

    /** Creates a GRN when no GRN number is given, otherwise updates it. Returns the GRN number. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody HeaderRequest headerRequest) {
        return ResponseEntity.ok(service.createOrUpdateGrn(headerRequest));
    }

    @GetMapping("/{grnNumber}")
    public ResponseEntity<HeaderResponse> getGrnData(@PathVariable String grnNumber) {
        return ResponseEntity.ok(service.getGrn(CurrentUser.zid(), grnNumber));
    }

    @GetMapping("/by-filter")
    public Page<HeaderXcusDto> getFilteredGrn(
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
        return service.getGrnByFilter(CurrentUser.zid(), user.orElse(""), superior.orElse(""), status.orElse(""), xwh.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"), xcus.orElse(""),
                page, size, sortBy, ascending);
    }

    @PostMapping("/confirmGRN")
    public ResponseEntity<HeaderRequest> confirmGRN(@RequestBody ConfirmTrnDto confirmGrn) {
        return ResponseEntity.ok(service.confirmGRN(CurrentUser.zid(), confirmGrn.getZemail(), confirmGrn.getXgrnnum(),
                confirmGrn.getXdate(), confirmGrn.getXwh(), confirmGrn.getLen()));
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(service.generateReport(CurrentUser.zid(), startDate, endDate, partyId, store, status, pageable));
    }
}
