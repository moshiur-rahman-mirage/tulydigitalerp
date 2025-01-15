package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.SalesDetailItemRequest;
import com.moshiur.tulydigital.dto.SalesHeaderRequest;
import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesDetail;
import com.moshiur.tulydigital.model.SalesHeader;
import com.moshiur.tulydigital.repository.SalesDetailRepository;
import com.moshiur.tulydigital.repository.SalesRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/sales")
public class SalesController extends BaseController<SalesHeader, SalesHeaderId> {
    @Autowired
    private SalesService salesService;
    @Autowired
    private SalesRepository headerRepository;
    @Autowired
    private SalesDetailRepository detailRepository;


    @PostMapping("/create")
    public ResponseEntity<String> createSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {
        // Check for duplicate items in the request
        Set<String> itemSet = new HashSet<>();
        for (SalesDetailItemRequest item : salesHeaderRequest.getItems()) {
            if (!itemSet.add(item.getXitem())) {
                // Duplicate xitem found, return an error response
                return ResponseEntity.badRequest().body("Item " + item.getXitem() + " is duplicated in the sales request.");
            }
        }

        // Generate a unique sales invoice number
        String generatedInvoiceNumber = salesService.generateTransactionNumber("salesheader", "xinvoicenumber", "INV-", 6);

        // Create the sales header object
        SalesHeader header = new SalesHeader();
        header.setXstatussales("Open"); // Set the initial status
        header.setXref(salesHeaderRequest.getXref());
        header.setXnote(salesHeaderRequest.getXnote());
        header.setXwh(salesHeaderRequest.getXwh());
        header.setZid(salesHeaderRequest.getZid());
        header.setXinvoicenumber(generatedInvoiceNumber); // Set the generated invoice number
        header.setXcus(salesHeaderRequest.getXcus());
        header.setXdate(salesHeaderRequest.getXdate());

        // Save the sales header
        headerRepository.save(header);

        // Create and save the sales detail records
        int rowNumber = 1;
        for (SalesDetailItemRequest item : salesHeaderRequest.getItems()) {
            SalesDetail detail = new SalesDetail();
            detail.setXinvoicenumber(generatedInvoiceNumber); // Link to the header
            detail.setZid(header.getZid());
            detail.setXrow(rowNumber++); // Increment row number for each item
            detail.setXitem(item.getXitem());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate())); // Calculate line amount

            // Save the sales detail
            detailRepository.save(detail);
        }

        // Return the generated invoice number
        return ResponseEntity.ok(generatedInvoiceNumber);
    }


    @PostMapping("/update")
    public ResponseEntity<String> updateSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {
        try {
            String invoiceNumber = salesHeaderRequest.getXinvoicenumber();
            if (invoiceNumber == null || invoiceNumber.isEmpty()) {
                throw new IllegalArgumentException("Invoice number is required for update.");
            }

            // Validate for duplicate items in the request
            Set<String> itemSet = new HashSet<>();
            for (SalesDetailItemRequest item : salesHeaderRequest.getItems()) {
                if (!itemSet.add(item.getXitem())) {
                    throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the sales request.");
                }
            }

            // Retrieve the existing sales header
            SalesHeader existingHeader = headerRepository.findHeaderByZidAndXinvoicenumber(salesHeaderRequest.getZid(), invoiceNumber);
            if (existingHeader == null) {
                throw new IllegalArgumentException("Sales invoice not found.");
            }

            // Update header fields
            existingHeader.setXref(salesHeaderRequest.getXref());
            existingHeader.setXnote(salesHeaderRequest.getXnote());
            existingHeader.setXwh(salesHeaderRequest.getXwh());
            existingHeader.setXcus(salesHeaderRequest.getXcus());
            existingHeader.setXdate(salesHeaderRequest.getXdate());

            // Save the updated header
            headerRepository.save(existingHeader);

            // Retrieve existing details for the sales invoice
            List<SalesDetail> existingDetails = detailRepository.findByZidAndXinvoicenumber(salesHeaderRequest.getZid(), invoiceNumber);
            Map<String, SalesDetail> existingDetailMap = existingDetails.stream()
                    .collect(Collectors.toMap(SalesDetail::getXitem, detail -> detail)); // Map by Xitem

            // Process items from the request
            int maxRowNumber = existingDetails.stream()
                    .mapToInt(SalesDetail::getXrow)
                    .max()
                    .orElse(0); // If no existing rows, start from 0

            Set<String> requestItems = salesHeaderRequest.getItems().stream()
                    .map(SalesDetailItemRequest::getXitem)
                    .collect(Collectors.toSet());

            for (SalesDetailItemRequest item : salesHeaderRequest.getItems()) {
                SalesDetail detail = existingDetailMap.get(item.getXitem());

                if (detail != null) {
                    // Update existing item
                    System.out.println("Updating item: " + item.getXitem());
                    detail.setXqty(item.getXqty());
                    detail.setXrate(item.getXrate());
                    detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    detailRepository.save(detail);
                } else {
                    // Add new item
                    System.out.println("Adding new item: " + item.getXitem());
                    SalesDetail newDetail = new SalesDetail();
                    newDetail.setXinvoicenumber(invoiceNumber);
                    newDetail.setZid(existingHeader.getZid());
                    newDetail.setXrow(++maxRowNumber); // Assign a new row number
                    newDetail.setXitem(item.getXitem());
                    newDetail.setXqty(item.getXqty());
                    newDetail.setXrate(item.getXrate());
                    newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    detailRepository.save(newDetail);
                }
            }

            // Delete items that are not present in the request
            for (SalesDetail existingDetail : existingDetails) {
                if (!requestItems.contains(existingDetail.getXitem())) {
                    System.out.println("Deleting item: " + existingDetail.getXitem());
                    detailRepository.delete(existingDetail);
                }
            }

            return ResponseEntity.ok(invoiceNumber);
        } catch (IllegalArgumentException ex) {
            throw ex; // Re-throw validation exceptions
        } catch (Exception ex) {
            // Log and throw unexpected errors to the handler
            ex.printStackTrace();
            throw new RuntimeException("An error occurred while updating the sales invoice.");
        }
    }



    @Override
    protected CommonService<SalesHeader, SalesHeaderId> getService() {
        return salesService;
    }
}
