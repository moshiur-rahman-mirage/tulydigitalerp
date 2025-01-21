package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.model.*;
import com.moshiur.tulydigital.repository.PaymentAndCollectionRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PaymentAndCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/paymentandcollection")
@RequiredArgsConstructor
public class PaymentAndCollectionController extends BaseController <PaymentAndCollection, PaymentAndCollectionId>{
    @Autowired
    private final PaymentAndCollectionService service;

    @Autowired
    private PaymentAndCollectionRepository repository;
    @Override
    protected CommonService<PaymentAndCollection, PaymentAndCollectionId> getService() {
        return service;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPaymentOrCollection(@RequestBody PayAndReceieveBalanceDto dto) {
        String prefix="";
        if (dto.getXtype().equals("Payment")){
            prefix="PM--";
        } else if (dto.getXtype().equals("Collection")) {
            prefix="COL-";
        }

        if(dto.getXlineamt()==null || dto.getXlineamt().compareTo(BigDecimal.ZERO)<0){
            return ResponseEntity.badRequest().body(new ApiError("Please enter valid amount!"));
        }

        String generatedKey=service.generateTransactionNumberWithYear("paymentandcollection","xtrnnumber",prefix,6,true);
        System.out.println(generatedKey);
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
        ApiResponse response = new ApiResponse(generatedKey,"Created successfully!");
        return ResponseEntity.ok(response);
    }


    @PostMapping("/update")
    public ResponseEntity<?> updatePaymentAndCollection(@RequestBody PayAndReceieveBalanceDto dto) {
        try {
            String xtrnnumber = dto.getXtrnnumber();
            PaymentAndCollection existingPayment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);

            if (xtrnnumber == null || xtrnnumber.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiError("Transaction number is required for update."));
            }else if (existingPayment == null) {
                return ResponseEntity.badRequest().body(new ApiError("Transaction number: " + xtrnnumber+" Not found!"));
            }else if(dto.getXlineamt()==null || dto.getXlineamt().compareTo(BigDecimal.ZERO)<0){
                return ResponseEntity.badRequest().body(new ApiError("Please enter valid amount!"));
            }

            existingPayment.setXref(dto.getXref());
            existingPayment.setXnote(dto.getXnote());
            existingPayment.setXwh(dto.getXwh());
            existingPayment.setXcus(dto.getXcus());
            existingPayment.setXdate(dto.getXdate());
            existingPayment.setXlineamt(dto.getXlineamt());
            repository.save(existingPayment);
            ApiResponse response = new ApiResponse(xtrnnumber,"Updated successfully!");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new ApiError("An error occurred while updating PaymentAndCollection."));
        }
    }


    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody PayAndReceieveBalanceDto headerRequest){
        String grnNumber = headerRequest.getXtrnnumber();
        if (grnNumber == null || grnNumber.isEmpty()) {
            return createPaymentOrCollection(headerRequest);
        }else{
            return updatePaymentAndCollection(headerRequest);
        }
    }

    @GetMapping("/by-filter/{zid}")
    public Page<PayAndReceieveBalanceDto> getFilteredPaymentCollection(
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
        String allUser= user.orElse("");
        String finalXwh= xwh.orElse("");
        String finalFromDate=fromDate.orElse("");
        String finalToDate=toDate.orElse("");
        String finalXcus=xcus.orElse("");
        return service.getPaymentCollectionByFilter(zid,allUser,finalStatus,finalXwh,finalFromDate,finalToDate,finalXcus,xtype,page, size, sortBy, ascending);
    }

    @GetMapping("/{zid}/{xtrnnumber}")
    public ResponseEntity<?> getCollection(@PathVariable int zid, @PathVariable String xtrnnumber) {

        PaymentAndCollection paymentAndCollection = repository.findByZidAndXtrnnumber(zid, xtrnnumber);

        if (paymentAndCollection == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiError("No record found for zid: " + zid + " and collection: " + xtrnnumber));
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
