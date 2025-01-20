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
        collection.setXtype(dto.getXtype());
        repository.save(collection);
        return ResponseEntity.ok(generatedKey);
    }


    @PostMapping("/update")
    public ResponseEntity<String> updatePaymentAndCollection(@RequestBody PaymentAndCollectionDto dto) {
        try {
            String xtrnnumber = dto.getXtrnnumber();
            System.out.println(xtrnnumber);
            System.out.println(dto.getZid());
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
//            existingPayment.setXstatus(dto.getXstatus());
//            existingPayment.setXstatusap(dto.getXstatusap());

            // Save the updated entity
            repository.save(existingPayment);

            return ResponseEntity.ok( xtrnnumber);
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
            @RequestParam String xtype,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xtrnnumber") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        System.out.println("xtype: " + xtype);
        System.out.println("zid: " + zid);
        System.out.println("fromDate: " + fromDate);
        System.out.println("toDate: " + toDate);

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

        System.out.println(zid);
        System.out.println(xtrnnumber);
        System.out.println(repository.findByZidAndXtrnnumber(zid,xtrnnumber));
        PaymentAndCollection paymentAndCollection = repository.findByZidAndXtrnnumber(zid, xtrnnumber);

        if (paymentAndCollection == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No record found for zid: " + zid + " and collection: " + xtrnnumber);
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
        System.out.println("mmmmmmmmmmmmmmmmmmmmmmmmmmmmmm");
        return service.confirm(zid, zemail, xtrnnum, xdate, xwh, len);
    }
}
