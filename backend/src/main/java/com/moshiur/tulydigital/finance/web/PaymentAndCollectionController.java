package com.moshiur.tulydigital.finance.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.finance.domain.PaymentAndCollection;
import com.moshiur.tulydigital.finance.domain.PaymentAndCollectionId;
import com.moshiur.tulydigital.finance.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.finance.service.PaymentAndCollectionService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/paymentandcollection")
public class PaymentAndCollectionController extends BaseController<PaymentAndCollection, PaymentAndCollectionId> {

    private final PaymentAndCollectionService service;

    public PaymentAndCollectionController(PaymentAndCollectionService service) {
        this.service = service;
    }

    @Override
    protected CommonService<PaymentAndCollection, PaymentAndCollectionId> getService() {
        return service;
    }

    /** Creates the payment/collection when no transaction number is given, otherwise updates it. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<ApiResponse> createOrUpdate(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        if (xtrnnumber == null || xtrnnumber.isEmpty()) {
            return ResponseEntity.ok(new ApiResponse(service.createPaymentOrCollection(dto), "Created successfully!"));
        }
        return ResponseEntity.ok(new ApiResponse(service.updatePaymentOrCollection(dto), "Updated successfully!"));
    }

    @GetMapping("/by-filter/{xtype}")
    public Page<PayAndReceieveBalanceDto> getFilteredPaymentCollection(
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
        return service.getPaymentCollectionByFilter(CurrentUser.zid(), user.orElse(""), status.orElse(""), xwh.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"), xcus.orElse(""),
                xtype, page, size, sortBy, ascending);
    }

    @GetMapping("/{xtrnnumber}")
    public ResponseEntity<HeaderResponse> getCollection(@PathVariable String xtrnnumber) {
        return ResponseEntity.ok(service.getPaymentOrCollection(CurrentUser.zid(), xtrnnumber));
    }

    @PostMapping("/confirm")
    public HeaderRequest confirm(@RequestBody ConfirmTrnDto confirmTrn) {
        return service.confirm(confirmTrn);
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
