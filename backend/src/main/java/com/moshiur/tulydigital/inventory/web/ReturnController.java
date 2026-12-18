package com.moshiur.tulydigital.inventory.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.inventory.domain.ReturnHeaderId;
import com.moshiur.tulydigital.inventory.domain.Returnheader;
import com.moshiur.tulydigital.inventory.service.ReturnService;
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
@RequestMapping("/api/return")
public class ReturnController extends BaseController<Returnheader, ReturnHeaderId> {

    private final ReturnService service;

    public ReturnController(ReturnService service) {
        this.service = service;
    }

    @Override
    protected CommonService<Returnheader, ReturnHeaderId> getService() {
        return service;
    }

    /** Creates a return when no return number is given, otherwise updates it. Returns the return number. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody HeaderRequest headerRequest) {
        return ResponseEntity.ok(service.createOrUpdateReturn(headerRequest));
    }

    @GetMapping("/{rtnNumber}")
    public ResponseEntity<HeaderResponse> getGrnData(@PathVariable String rtnNumber) {
        return ResponseEntity.ok(service.getReturn(CurrentUser.zid(), rtnNumber));
    }

    @GetMapping("/filteredReturnList")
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
            @RequestParam(defaultValue = "xtrnxnum") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {
        return service.getAllFilteredReturn(CurrentUser.zid(), user.orElse(""), superior.orElse(""), status.orElse(""), xwh.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"), xcus.orElse(""),
                page, size, sortBy, ascending);
    }

    @PostMapping("/confirmReturn")
    public ResponseEntity<Returnheader> confirmReturn(@RequestBody ConfirmTrnDto confirmTrn) {
        return ResponseEntity.ok(service.confirm(confirmTrn));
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
