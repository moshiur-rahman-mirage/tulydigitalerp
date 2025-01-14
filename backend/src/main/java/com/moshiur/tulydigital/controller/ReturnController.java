package com.moshiur.tulydigital.controller;


import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.ReturnHeaderId;
import com.moshiur.tulydigital.model.ApiError;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.model.ReturnDetail;
import com.moshiur.tulydigital.model.Returnheader;
import com.moshiur.tulydigital.repository.*;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/return")
public class ReturnController extends BaseController<Returnheader, ReturnHeaderId> {

    @Autowired
    private ReturnHeaderRepository returnHeaderRepository;

    @Autowired
    private ReturnService service;

    @Autowired
    private ReturnDetailRepository returnDetailRepository;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/create")
    public ResponseEntity<String> createReturn(@RequestBody HeaderRequest headerRequest) {

        Set<String> itemSet = new HashSet<>();
        for (DetailItemRequest item : headerRequest.getItems()) {
            if (!itemSet.add(item.getXitem())) {
                // Duplicate xitem found, return an error response
                return ResponseEntity.badRequest().body("Item " + item.getXitem() + " is duplicated in the GRN request.");
            }
        }

        String generatedKey= service.generateTransactionNumber("returnheader","xtrnxnum","RTN-",6);
        Returnheader header = new Returnheader();
        header.setXstatus("Open");
        header.setXref(headerRequest.getXref());
        header.setXnote(headerRequest.getXnote());
        header.setXwh(headerRequest.getXwh());
        header.setZid(headerRequest.getZid());
        header.setXtrnxnum(generatedKey);
        header.setXcus(headerRequest.getXcus());
        header.setXdate(headerRequest.getXdate());
        header.setZauserid(headerRequest.getZauserid());
        returnHeaderRepository.save(header);


        int rowNumber = 1;
        for (DetailItemRequest item : headerRequest.getItems()) {
            ReturnDetail detail = new ReturnDetail();
            detail.setXtrnxnum(generatedKey);
            detail.setZid(header.getZid());
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
            returnDetailRepository.save(detail);
        }

        return ResponseEntity.ok(generatedKey);
    }






    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody HeaderRequest headerRequest){
        String returnNumber = headerRequest.getXtrnxnum();
        System.out.println(returnNumber);
        if (returnNumber == null || returnNumber.isEmpty()) {
            return createReturn(headerRequest);
        }else{
            return updateReturn(headerRequest);
        }
    }



    @PostMapping("/update")
    public ResponseEntity<String> updateReturn(@RequestBody HeaderRequest headerRequest) {
        try {

            String rtnNumber = headerRequest.getXtrnxnum();
            if (rtnNumber == null || rtnNumber.isEmpty()) {
                throw new IllegalArgumentException("Return number is required for update.");
            }

            // Validate for duplicate items in the request
            Set<String> itemSet = new HashSet<>();
            for (DetailItemRequest item : headerRequest.getItems()) {
                if (!itemSet.add(item.getXitem())) {
                    throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the GRN request.");

                }
            }


            // Retrieve the existing GRN header
            Returnheader existingHeader = returnHeaderRepository.findHeaderByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
            if (existingHeader == null) {
                throw new IllegalArgumentException("GRN not found.");
            }

            existingHeader.setXref(headerRequest.getXref());
            existingHeader.setXnote(headerRequest.getXnote());
            existingHeader.setXwh(headerRequest.getXwh());
            existingHeader.setXcus(headerRequest.getXcus());
            existingHeader.setXdate(headerRequest.getXdate());

            returnHeaderRepository.save(existingHeader);


            List<ReturnDetail> existingDetails = returnDetailRepository.findByZidAndXtrnxnum(headerRequest.getZid(), rtnNumber);
            Map<String, ReturnDetail> existingDetailMap = existingDetails.stream()
                    .collect(Collectors.toMap(ReturnDetail::getXitem, detail -> detail)); // Map by Xitem


            // Process items from the request
            int maxRowNumber = existingDetails.stream()
                    .mapToInt(ReturnDetail::getXrow)
                    .max()
                    .orElse(0); // If no existing rows, start from 0

            Set<String> requestItems = headerRequest.getItems().stream()
                    .map(DetailItemRequest::getXitem)
                    .collect(Collectors.toSet());


            for (DetailItemRequest item : headerRequest.getItems()) {
                ReturnDetail detail = existingDetailMap.get(item.getXitem());

                if (detail != null) {
                    // Update existing item
                    System.out.println("Updating item: " + item.getXitem());
                    detail.setXqty(item.getXqty());
                    detail.setXrate(item.getXrate());
                    detail.setXrate(item.getXrate());
                    detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    returnDetailRepository.save(detail);
                } else {
                    System.out.println("Adding new item: " + item.getXitem());
                    ReturnDetail newDetail = new ReturnDetail();
                    newDetail.setXtrnxnum(rtnNumber);
                    newDetail.setZid(existingHeader.getZid());
                    newDetail.setXrow(++maxRowNumber);
                    newDetail.setXitem(item.getXitem());
                    newDetail.setXqty(item.getXqty());
                    newDetail.setXrate(item.getXrate());
                    newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
                    returnDetailRepository.save(newDetail);
                }

                for (ReturnDetail existingDetail : existingDetails) {
                    if (!requestItems.contains(existingDetail.getXitem())) {
                        System.out.println("Deleting item: " + existingDetail.getXitem());
                        returnDetailRepository.delete(existingDetail);
                    }
                }
            }

            return ResponseEntity.ok(rtnNumber);
        }catch(IllegalArgumentException ex){
            throw ex;
        }catch (Exception ex) {
            // Log and throw unexpected errors to the handler
            ex.printStackTrace();
            throw new RuntimeException("An error occurred while updating GRN.");
        }
    }



    @GetMapping("/{zid}/{rtnNumber}")
    public ResponseEntity<?> getGrnData(@PathVariable int zid, @PathVariable String rtnNumber) {
        HeaderCusDTO dto = returnHeaderRepository.findHeaderWithCustomerName(zid, rtnNumber);

        if (dto  == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Return not found with number: " + rtnNumber);
        }

        Returnheader header = dto.getReturnHeader();
        String supName = dto.getSupplierName();

        List<Object[]> detailsWithItems = returnDetailRepository.findDetailsWithItem(zid, rtnNumber);

        List<DetailResponse> detailResponses = detailsWithItems.stream()
                .map(row -> {
                    ReturnDetail detail = (ReturnDetail) row[0];
                    Product item = (Product) row[1];

                    // Create a response object with both Receivedetail and Item data
                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXqty(detail.getXqty());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());

                    return detailResponse;
                })
                .collect(Collectors.toList());

        HeaderResponse response = new HeaderResponse();
        response.setXtrnxnum(header.getXtrnxnum());
        response.setXgrnnum(header.getXgrnnum());
        response.setXref(header.getXref());
        response.setXorg(supName);
        response.setXcusdesc(supName);
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setZauserid(header.getZauserid());
        response.setDetails(detailResponses);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/filteredReturnList/{zid}")
    public Page<HeaderXcusDto> getFilteredGrn(
            @PathVariable int zid,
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


        String finalSuperior = superior.orElse("");
        String finalStatus = status.orElse("");
        String allUser= user.orElse("");
        String finalXwh= xwh.orElse("");
        String finalFromDate=fromDate.orElse("");
        String finalToDate=toDate.orElse("");
        String finalXcus=xcus.orElse("");
        return service.getAllFilteredReturn(zid,allUser,finalSuperior,finalStatus,finalXwh,finalFromDate,finalToDate,finalXcus,page, size, sortBy, ascending);
    }


//    @PostMapping("/confirmReturn")
//    public Returnheader confirmReturn(@RequestBody ConfirmTrnDto confirmTrn) {
//        int zid = confirmTrn.getZid();
//        String zemail = confirmTrn.getZemail();
//        String trnnum = confirmTrn.getXtrnxnum();
//        Date xdate = confirmTrn.getXdate();
//        String xwh = confirmTrn.getXwh();
//        int len = confirmTrn.getLen();
//
//
//        return service.confirmReturn(zid, zemail, trnnum, xdate, xwh, len);
//    }

    @PostMapping("/confirmReturn")
    public ResponseEntity<?> confirmReturn(@RequestBody ConfirmTrnDto confirmTrn) {
        int zid = confirmTrn.getZid();
        String zemail = confirmTrn.getZemail();
        String trnnum = confirmTrn.getXtrnxnum();
        Date xdate = confirmTrn.getXdate();
        String xwh = confirmTrn.getXwh();
        int len = confirmTrn.getLen();

        try {
            // Call the service method to confirm the return
            Returnheader returnHeader = service.confirmReturn(zid, zemail, trnnum, xdate, xwh, len);

            // Return the successful response
            return ResponseEntity.ok(returnHeader);
        } catch (Exception e) {
            // Log the exception for debugging
            System.err.println("Error confirming return: " + e.getMessage());
            e.printStackTrace();

            // Extract the specific error message
            String fullErrorMessage = e.getMessage();
            String specificErrorMessage = extractErrorMessageUpToDelimiter(fullErrorMessage,"END_ERROR");
            ApiError apiError = new ApiError(specificErrorMessage);

            // Return a structured error response
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
        }
    }

    private String extractErrorMessageUpToDelimiter(String fullErrorMessage, String delimiter) {
        String prefix="Raised Exception: ";
        if (fullErrorMessage != null && fullErrorMessage.contains(delimiter)) {
            return fullErrorMessage.substring(fullErrorMessage.indexOf(prefix) + prefix.length(), fullErrorMessage.indexOf(delimiter)).trim();
        }
        return fullErrorMessage; // Fallback to the full message if the delimiter is not found
    }


    @Override
    protected CommonService<Returnheader, ReturnHeaderId> getService() {
        return service;
    }
}


