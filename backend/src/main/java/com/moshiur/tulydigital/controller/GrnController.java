package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.PogrnHeaderId;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.repository.CaitemRepository;
import com.moshiur.tulydigital.repository.PogrnHeaderRepository;
import com.moshiur.tulydigital.model.Pogrndetail;
import com.moshiur.tulydigital.model.Pogrnheader;
import com.moshiur.tulydigital.repository.PogrndetailRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PogrnHeaderService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/grn")
public class GrnController extends BaseController<Pogrnheader, PogrnHeaderId> {

    @Autowired
    private PogrnHeaderRepository pogrnheaderRepository;

    @Autowired
    private PogrnHeaderService service;

    @Autowired
    private final PrimaryKeyService primaryKeyService;



    @Autowired
    private PogrndetailRepository pogrndetailRepository;

    @Autowired
    private CaitemRepository caitemRepository;

    public GrnController(PrimaryKeyService primaryKeyService) {
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createGrn(@RequestBody GrnRequest grnRequest) {
        // Generate GRN number (you can replace this logic with your own)


        Set<String> itemSet = new HashSet<>();
        for (GrnItem item : grnRequest.getItems()) {
            if (!itemSet.add(item.getXitem())) {
                // Duplicate xitem found, return an error response
                return ResponseEntity.badRequest().body("Item " + item.getXitem() + " is duplicated in the GRN request.");
            }
        }


//        String generatedKey=primaryKeyService.getGeneratedPrimaryKey(grnRequest.getZid(),"GRN Number","GRN-",6);
        String generatedKey= service.generateTransactionNumber("pogrnheader","xgrnnum","GRN-",6);
        // Create header object
        Pogrnheader header = new Pogrnheader();
        header.setXstatusdoc("Open");
        header.setXstatusgrn("Open");
        header.setXref(grnRequest.getXref());
        header.setXorg(grnRequest.getXorg());
        header.setXnote(grnRequest.getXnote());
        header.setXwh(grnRequest.getXwh());
        header.setZid(grnRequest.getZid());
        header.setXgrnnum(generatedKey);
        header.setXcus(grnRequest.getXcus());
        header.setXdate(grnRequest.getXdate());
        header.setZtime(LocalDateTime.now());
        header.setZauserid(grnRequest.getZauserid());

        pogrnheaderRepository.save(header);


        int rowNumber = 1;
        for (GrnItem item : grnRequest.getItems()) {
            Pogrndetail detail = new Pogrndetail();
            detail.setXgrnnum(generatedKey);
            detail.setZid(header.getZid());
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXqtygrn(item.getXqtygrn());
            detail.setXrate(item.getXrate());
            detail.setXrategrn(item.getXrate());
            detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
            detail.setZtime(LocalDateTime.now());
            detail.setZutime(LocalDateTime.now());
            pogrndetailRepository.save(detail);
        }

        return ResponseEntity.ok(generatedKey);
    }






    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody GrnRequest grnRequest){
        String grnNumber = grnRequest.getXgrnnum();
        System.out.println(grnNumber);
        if (grnNumber == null || grnNumber.isEmpty()) {
            return createGrn(grnRequest);
        }else{
            return updateGrn(grnRequest);
        }
    }



    @PostMapping("/update")
    public ResponseEntity<String> updateGrn(@RequestBody GrnRequest grnRequest) {
        try {

            String grnNumber = grnRequest.getXgrnnum();
            if (grnNumber == null || grnNumber.isEmpty()) {
                throw new IllegalArgumentException("GRN number is required for update.");
            }

            // Validate for duplicate items in the request
            Set<String> itemSet = new HashSet<>();
            for (GrnItem item : grnRequest.getItems()) {
                if (!itemSet.add(item.getXitem())) {
                    throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the GRN request.");

                }
            }

            System.out.println("2");

            // Retrieve the existing GRN header
            Pogrnheader existingHeader = pogrnheaderRepository.findHeaderByZidAndXgrnnum(grnRequest.getZid(), grnNumber);
            if (existingHeader == null) {
                throw new IllegalArgumentException("GRN not found.");
            }

            // Update header fields
            existingHeader.setXref(grnRequest.getXref());
            existingHeader.setXorg(grnRequest.getXorg());
            existingHeader.setXnote(grnRequest.getXnote());
            existingHeader.setXwh(grnRequest.getXwh());
            existingHeader.setXcus(grnRequest.getXcus());
            existingHeader.setXdate(grnRequest.getXdate());
            existingHeader.setZutime(LocalDateTime.now());

            pogrnheaderRepository.save(existingHeader);


            // Retrieve existing details for the GRN
            List<Pogrndetail> existingDetails = pogrndetailRepository.findByZidAndXgrnnum(grnRequest.getZid(), grnNumber);
            Map<String, Pogrndetail> existingDetailMap = existingDetails.stream()
                    .collect(Collectors.toMap(Pogrndetail::getXitem, detail -> detail)); // Map by Xitem


            // Process items from the request
            int maxRowNumber = existingDetails.stream()
                    .mapToInt(Pogrndetail::getXrow)
                    .max()
                    .orElse(0); // If no existing rows, start from 0

            Set<String> requestItems = grnRequest.getItems().stream()
                    .map(GrnItem::getXitem)
                    .collect(Collectors.toSet());


            for (GrnItem item : grnRequest.getItems()) {
                Pogrndetail detail = existingDetailMap.get(item.getXitem());

                if (detail != null) {
                    // Update existing item
                    System.out.println("Updating item: " + item.getXitem());
                    detail.setXqtygrn(item.getXqtygrn());
                    detail.setXrate(item.getXrate());
                    detail.setXrategrn(item.getXrate());
                    detail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
                    detail.setZutime(LocalDateTime.now());
                    pogrndetailRepository.save(detail);
                } else {
                    // Add new item
                    System.out.println("Adding new item: " + item.getXitem());
                    Pogrndetail newDetail = new Pogrndetail();
                    newDetail.setXgrnnum(grnNumber);
                    newDetail.setZid(existingHeader.getZid());
                    newDetail.setXrow(++maxRowNumber); // Assign a new row number
                    newDetail.setXitem(item.getXitem());
                    newDetail.setXqtygrn(item.getXqtygrn());
                    newDetail.setXrate(item.getXrate());
                    newDetail.setXlineamt(item.getXqtygrn().multiply(item.getXrate()));
                    newDetail.setZtime(LocalDateTime.now());
                    newDetail.setZutime(LocalDateTime.now());
                    pogrndetailRepository.save(newDetail);
                }

                // Delete items that are not present in the request
                for (Pogrndetail existingDetail : existingDetails) {
                    if (!requestItems.contains(existingDetail.getXitem())) {
                        System.out.println("Deleting item: " + existingDetail.getXitem());
                        pogrndetailRepository.delete(existingDetail);
                    }
                }
            }

            return ResponseEntity.ok(grnNumber);
        }catch(IllegalArgumentException ex){
            throw ex;
        }catch (Exception ex) {
            // Log and throw unexpected errors to the handler
            ex.printStackTrace();
            throw new RuntimeException("An error occurred while updating GRN.");
        }
    }



    @GetMapping("/{zid}/{grnNumber}")
    public ResponseEntity<?> getGrnData(@PathVariable int zid, @PathVariable String grnNumber) {
        // Fetch the GRN header
        GrnHeaderWithSupplierDto dto = pogrnheaderRepository.findHeaderWithCustomerName(zid, grnNumber);

        if (dto  == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("GRN not found with number: " + grnNumber);
        }

        Pogrnheader header = dto.getHeader();
        String supName = dto.getSupplierName();

        // Fetch GRN details with associated item data
        List<Object[]> detailsWithItems = caitemRepository.findDetailsWithItem(zid, grnNumber);

        // Map the results to a response structure
        List<GrnDetailResponse> detailResponses = detailsWithItems.stream()
                .map(row -> {
                    Pogrndetail detail = (Pogrndetail) row[0];
                    Product item = (Product) row[1];

                    // Create a response object with both Pogrndetail and Item data
                    GrnDetailResponse detailResponse = new GrnDetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXqtygrn(detail.getXqtygrn());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());
                    // Add more fields as necessary

                    return detailResponse;
                })
                .collect(Collectors.toList());

        // Build the response
        GrnResponse response = new GrnResponse();
        response.setXgrnnum(header.getXgrnnum());
        response.setXstatusdoc(header.getXstatusdoc());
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


    @GetMapping("/filteredGrnList/{zid}")
    public Page<PogrnheaderXcusdto> getFilteredGrn(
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
            @RequestParam(defaultValue = "xgrnnum") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {


        String finalSuperior = superior.orElse("");
        String finalStatus = status.orElse("");
        String allUser= user.orElse("");
        String finalXwh= xwh.orElse("");
        String finalFromDate=fromDate.orElse("");
        String finalToDate=toDate.orElse("");
        String finalXcus=xcus.orElse("");
        return service.getAllFilteredGrn(zid,allUser,finalSuperior,finalStatus,finalXwh,finalFromDate,finalToDate,finalXcus,page, size, sortBy, ascending);
    }


    @PostMapping("/confirmGRN")
    public GrnRequest confirmGRN(@RequestBody ConfirmTrnDto confirmGrn) {
        int zid = confirmGrn.getZid();
        String zemail = confirmGrn.getZemail();
        String xgrnnum = confirmGrn.getXgrnnum();
        Date xdate = confirmGrn.getXdate();
        String xwh = confirmGrn.getXwh();
        int len = confirmGrn.getLen();

        return service.confirmGRN(zid, zemail, xgrnnum, xdate, xwh, len);
    }


    @Override
    protected CommonService<Pogrnheader, PogrnHeaderId> getService() {
        return service;
    }
}

