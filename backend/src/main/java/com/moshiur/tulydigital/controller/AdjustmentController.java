package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.AdjustmentId;
import com.moshiur.tulydigital.model.Adjustment;
import com.moshiur.tulydigital.model.ApiError;
import com.moshiur.tulydigital.repository.AdjustmentRepository;
import com.moshiur.tulydigital.service.AdjustmentService;
import com.moshiur.tulydigital.service.CommonService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.http.HttpResponse;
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

    @Override
    protected CommonService<Adjustment, AdjustmentId> getService() {
        return service;
    }

    public ResponseEntity<?> createAdjustment(@RequestBody PayAndReceieveBalanceDto dto) {
        String prefix = "ADJ-";

        if (dto.getXtype().equals("Supplier")){
            prefix="SADJ";
        }else{
            prefix="CADJ";
        }

        if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body(new ApiError("Please enter a valid amount!"));
        }

        String generatedKey = service.generateTransactionNumberWithYear("adjustment", "xtrnnumber", prefix, 6, true);
        System.out.println(generatedKey);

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

        repository.save(adjustment);

        ApiResponse response = new ApiResponse(generatedKey, "Adjustment created successfully!");
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> updateAdjustment(@RequestBody PayAndReceieveBalanceDto dto) {
        try {
            String xtrnnumber = dto.getXtrnnumber();
            Adjustment existingAdjustment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);

            if (xtrnnumber == null || xtrnnumber.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiError("Transaction number is required for update."));
            } else if (existingAdjustment == null) {
                return ResponseEntity.badRequest().body(new ApiError("Transaction number: " + xtrnnumber + " Not found!"));
            } else if (dto.getXlineamt() == null || dto.getXlineamt().compareTo(BigDecimal.ZERO) < 0) {
                return ResponseEntity.badRequest().body(new ApiError("Please enter a valid amount!"));
            }else if (dto.getXcus() == null || dto.getXcus()=="") {
                return ResponseEntity.badRequest().body(new ApiError("Please Select Party!"));
            }

            existingAdjustment.setXref(dto.getXref());
            existingAdjustment.setXnote(dto.getXnote());
            existingAdjustment.setXwh(dto.getXwh());
            existingAdjustment.setXcus(dto.getXcus());
            existingAdjustment.setXadjtype(dto.getXadjtype());
            existingAdjustment.setXdate(dto.getXdate());
            existingAdjustment.setXlineamt(dto.getXlineamt());

            repository.save(existingAdjustment);

            ApiResponse response = new ApiResponse(xtrnnumber, "Adjustment updated successfully!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new ApiError("An error occurred while updating Adjustment."));
        }
    }

    @PostMapping()
    public ResponseEntity<?> createOrUpdate(@RequestBody PayAndReceieveBalanceDto dto) {
        String xtrnnumber = dto.getXtrnnumber();
        if (xtrnnumber == null || xtrnnumber.isEmpty()) {
            return createAdjustment(dto);
        } else {
            return updateAdjustment(dto);
        }
    }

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

    @GetMapping("/{zid}/{xtrnnumber}")
    public ResponseEntity<?> getAdjustment(@PathVariable int zid, @PathVariable String xtrnnumber) {
        Adjustment adjustment = repository.findByZidAndXtrnnumber(zid, xtrnnumber);

        if (adjustment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiError("No record found for zid: " + zid + " and adjustment: " + xtrnnumber));
        }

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

        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    public HeaderRequest confirm(@RequestBody ConfirmTrnDto confirmTrn) {
        int zid = confirmTrn.getZid();
        String zemail = confirmTrn.getZemail();
        String xtrnnum = confirmTrn.getXtrnxnum();
        Date xdate = confirmTrn.getXdate();
        String xwh = confirmTrn.getXwh();
        int len = confirmTrn.getLen();

        System.out.println(xtrnnum);
        confirmTrn.toString();

        return service.confirm(zid, zemail, xtrnnum, xdate, xwh, len);
    }
}