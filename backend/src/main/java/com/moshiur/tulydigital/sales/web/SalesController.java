package com.moshiur.tulydigital.sales.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.sales.domain.SalesHeader;
import com.moshiur.tulydigital.sales.domain.SalesHeaderId;
import com.moshiur.tulydigital.sales.dto.SalesHeaderRequest;
import com.moshiur.tulydigital.sales.service.SalesService;
import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.HeaderRequest;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;
import com.moshiur.tulydigital.shared.dto.HeaderXcusDto;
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
@RequestMapping("api/sales")
public class SalesController extends BaseController<SalesHeader, SalesHeaderId> {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @Override
    protected CommonService<SalesHeader, SalesHeaderId> getService() {
        return salesService;
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createSales(@RequestBody SalesHeaderRequest request) {
        String invoiceNumber = salesService.createInvoice(request);
        return new ResponseEntity<>(new ApiResponse(invoiceNumber, "Invoice created successfully!"), HttpStatus.CREATED);
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse> updateSales(@RequestBody SalesHeaderRequest request) {
        String invoiceNumber = salesService.updateInvoice(request);
        return ResponseEntity.ok(new ApiResponse(invoiceNumber, "Invoice updated successfully!"));
    }

    /** Creates the invoice when no invoice number is given, otherwise updates it. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<ApiResponse> createOrUpdate(@RequestBody SalesHeaderRequest request) {
        String invNum = request.getXinvoicenumber();
        return invNum == null || invNum.isEmpty() ? createSales(request) : updateSales(request);
    }

    @GetMapping("/by-filter/{xtype}")
    public Page<HeaderXcusDto> getFilteredGrn(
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
        return salesService.getSalesByFilter(CurrentUser.zid(), user.orElse(""), status.orElse(""), xwh.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"), xcus.orElse(""),
                xtype, page, size, sortBy, ascending);
    }

    @GetMapping("/{inv}")
    public ResponseEntity<HeaderResponse> getSalesData(@PathVariable String inv) {
        return ResponseEntity.ok(salesService.getInvoice(CurrentUser.zid(), inv));
    }

    @PostMapping("/confirm")
    public HeaderRequest confirmInvoice(@RequestBody ConfirmTrnDto confirmTrn) {
        return salesService.confirmInvoice(confirmTrn);
    }

    @GetMapping("/date-wise-report")
    public ResponseEntity<Page<HeaderResponse>> getPagedDetailedReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String partyId,
            @RequestParam(required = false) String store,
            @RequestParam String type,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(salesService.generateReport(CurrentUser.zid(), startDate, endDate, partyId, store, type, status, pageable));
    }
}
