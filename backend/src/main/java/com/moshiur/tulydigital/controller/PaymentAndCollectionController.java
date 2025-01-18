package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.PaymentAndCollectionId;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.model.PaymentAndCollection;
import com.moshiur.tulydigital.model.Receivedetail;
import com.moshiur.tulydigital.model.Receiveheader;
import com.moshiur.tulydigital.repository.PaymentAndCollectionRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PaymentAndCollectionService;
import com.moshiur.tulydigital.util.BaseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/paymentandcollection")
@RequiredArgsConstructor
public class PaymentAndCollectionController extends BaseController <PaymentAndCollection, PaymentAndCollectionId>{
    private final PaymentAndCollectionService service;

    @Autowired
    private PaymentAndCollectionRepository repository;

    @Override
    protected CommonService<PaymentAndCollection, PaymentAndCollectionId> getService() {
        return service;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createPaymentOrCollection(@RequestBody PaymentAndCollectionDto dto) {


        String generatedKey=service.generateTransactionNumberWithYear("paymentandcollection","xtrnnumber","COL-",6,true);
        System.out.println(generatedKey);
        // Create Party object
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
        repository.save(collection);
        return ResponseEntity.ok(generatedKey);
    }


    @PostMapping("/update")
    public ResponseEntity<String> updatePaymentAndCollection(@RequestBody PaymentAndCollectionDto dto) {
        try {
            String xtrnnumber = dto.getXtrnnumber();
            if (xtrnnumber == null || xtrnnumber.isEmpty()) {
                throw new IllegalArgumentException("Transaction number is required for update.");
            }

            PaymentAndCollection existingPayment = repository.findByZidAndXtrnnumber(dto.getZid(), xtrnnumber);
            if (existingPayment == null) {
                throw new IllegalArgumentException("PaymentAndCollection not found with transaction number: " + xtrnnumber);
            }

            // Update header fields
            existingPayment.setXref(dto.getXref());
            existingPayment.setXnote(dto.getXnote());
            existingPayment.setXwh(dto.getXwh());
            existingPayment.setXcus(dto.getXcus());
            existingPayment.setXdate(dto.getXdate());
            existingPayment.setXlineamt(dto.getXlineamt());
            existingPayment.setXstatus(dto.getXstatus());
            existingPayment.setXstatusap(dto.getXstatusap());

            // Save the updated entity
            repository.save(existingPayment);

            return ResponseEntity.ok("PaymentAndCollection updated successfully with transaction number: " + xtrnnumber);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("An error occurred while updating PaymentAndCollection.");
        }
    }


    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody PaymentAndCollectionDto headerRequest){
        String grnNumber = headerRequest.getXtrnnumber();
        if (grnNumber == null || grnNumber.isEmpty()) {
            return createPaymentOrCollection(headerRequest);
        }else{
            return updatePaymentAndCollection(headerRequest);
        }
    }

    @GetMapping("/by-filter/{zid}")
    public Page<PaymentAndCollectionDto> getFilteredPaymentCollection(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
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
        return service.getPaymentCollectionByFilter(zid,allUser,finalStatus,finalXwh,finalFromDate,finalToDate,finalXcus,page, size, sortBy, ascending);
    }
}
