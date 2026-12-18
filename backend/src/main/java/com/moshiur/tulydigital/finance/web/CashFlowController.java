package com.moshiur.tulydigital.finance.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.finance.service.CashFlowsService;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/cash-flow")
public class CashFlowController {


    private final CashFlowsService service;

    public CashFlowController(CashFlowsService service) {
        this.service = service;
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam String type,
            Pageable pageable
    ) {
        Page<HeaderResponse> reportPage = service.generateReport(CurrentUser.zid(), startDate, endDate, partyId, store, type, pageable);
        return ResponseEntity.ok(reportPage);
    }
}
