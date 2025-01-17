package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.*;
import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.*;
import com.moshiur.tulydigital.repository.CacusRepository;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.repository.SalesDetailRepository;
import com.moshiur.tulydigital.repository.SalesRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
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
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CacusRepository partyRepository;

    @PostMapping("/create")
    public ResponseEntity<String> createSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {
        String prefix="";
        validateDuplicateItems(salesHeaderRequest.getItems());
        validateItemsExistInProductMaster(salesHeaderRequest.getItems(), salesHeaderRequest.getZid());
        if(salesHeaderRequest.getXtype().equals("Sales")){
            prefix="INV-";
        }else {
            prefix="SLR-";
        }
        String generatedInvoiceNumber = salesService.generateTransactionNumber("salesheader", "xinvoicenumber", prefix, 6);
        SalesHeader header = createSalesHeader(salesHeaderRequest, generatedInvoiceNumber);
        headerRepository.save(header);
        createSalesDetails(salesHeaderRequest.getItems(), generatedInvoiceNumber, header.getZid());

        return ResponseEntity.ok(generatedInvoiceNumber);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateSales(@RequestBody SalesHeaderRequest salesHeaderRequest) {
        try {
            String invoiceNumber = salesHeaderRequest.getXinvoicenumber();
            validateInvoiceNumber(invoiceNumber);
            validateDuplicateItems(salesHeaderRequest.getItems());
            validateItemsExistInProductMaster(salesHeaderRequest.getItems(), salesHeaderRequest.getZid());

            SalesHeader existingHeader = getExistingSalesHeader(salesHeaderRequest.getZid(), invoiceNumber);
            updateSalesHeader(existingHeader, salesHeaderRequest);
            headerRepository.save(existingHeader);

            List<SalesDetail> existingDetails = detailRepository.findByZidAndXinvoicenumber(salesHeaderRequest.getZid(), invoiceNumber);
            Map<String, SalesDetail> existingDetailMap = mapExistingDetails(existingDetails);

            int maxRowNumber = getMaxRowNumber(existingDetails);
            Set<String> requestItems = getRequestItems(salesHeaderRequest.getItems());

            updateOrCreateSalesDetails(salesHeaderRequest.getItems(), existingDetailMap, invoiceNumber, existingHeader.getZid(), maxRowNumber);
            deleteRemovedItems(existingDetails, requestItems);

            return ResponseEntity.ok(invoiceNumber);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("An error occurred while updating the sales invoice.");
        }
    }

    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody SalesHeaderRequest headerRequest) {
        String invNum = headerRequest.getXinvoicenumber();
        if (invNum == null || invNum.isEmpty()) {
            return createSales(headerRequest);
        } else {
            return updateSales(headerRequest);
        }
    }

    @Override
    protected CommonService<SalesHeader, SalesHeaderId> getService() {
        return salesService;
    }

    private void validateDuplicateItems(List<SalesDetailItemRequest> items) {
        Set<String> itemSet = new HashSet<>();
        for (SalesDetailItemRequest item : items) {
            if (!itemSet.add(item.getXitem())) {
                throw new IllegalArgumentException("Item " + item.getXitem() + " is duplicated in the sales request.");
            }
        }
    }

    private SalesHeader createSalesHeader(SalesHeaderRequest salesHeaderRequest, String invoiceNumber) {
        SalesHeader header = new SalesHeader();
        header.setXstatussales("Open");
        validateCustomerExists(salesHeaderRequest.getZid(), salesHeaderRequest.getXcus());
        header.setXref(salesHeaderRequest.getXref());
        header.setXnote(salesHeaderRequest.getXnote());
        header.setXwh(salesHeaderRequest.getXwh());
        header.setZid(salesHeaderRequest.getZid());
        header.setXinvoicenumber(invoiceNumber);
        header.setXcus(salesHeaderRequest.getXcus());
        header.setXdate(salesHeaderRequest.getXdate());
        header.setXtype(salesHeaderRequest.getXtype());
        return header;
    }

    private void createSalesDetails(List<SalesDetailItemRequest> items, String invoiceNumber, Integer zid) {
        int rowNumber = 1;
        for (SalesDetailItemRequest item : items) {
            SalesDetail detail = new SalesDetail();
            detail.setXinvoicenumber(invoiceNumber);
            detail.setZid(zid);
            detail.setXrow(rowNumber++);
            detail.setXitem(item.getXitem());
            detail.setXqty(item.getXqty());
            detail.setXrate(item.getXrate());
            detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
            detailRepository.save(detail);
        }
    }

    private void validateInvoiceNumber(String invoiceNumber) {
        if (invoiceNumber == null || invoiceNumber.isEmpty()) {
            throw new IllegalArgumentException("Invoice number is required for update.");
        }
    }

    private SalesHeader getExistingSalesHeader(Integer zid, String invoiceNumber) {
        SalesHeader existingHeader = headerRepository.findByZidAndXinvoicenumber(zid, invoiceNumber);
        if (existingHeader == null) {
            throw new IllegalArgumentException("Sales invoice not found.");
        }
        return existingHeader;
    }

    private void updateSalesHeader(SalesHeader existingHeader, SalesHeaderRequest salesHeaderRequest) {
        validateCustomerExists(salesHeaderRequest.getZid(), salesHeaderRequest.getXcus());
        existingHeader.setXref(salesHeaderRequest.getXref());
        existingHeader.setXnote(salesHeaderRequest.getXnote());
        existingHeader.setXwh(salesHeaderRequest.getXwh());
        existingHeader.setXcus(salesHeaderRequest.getXcus());
        existingHeader.setXdate(salesHeaderRequest.getXdate());
    }

    private Map<String, SalesDetail> mapExistingDetails(List<SalesDetail> existingDetails) {
        return existingDetails.stream()
                .collect(Collectors.toMap(SalesDetail::getXitem, detail -> detail));
    }


    private void validateCustomerExists(Integer zid, String xcus) {
        boolean customerExists = partyRepository.existsByZidAndXcus(zid, xcus);
        if (!customerExists) {
            throw new IllegalArgumentException("Customer " + xcus + " does not exist in the customer master.");
        }
    }

    private int getMaxRowNumber(List<SalesDetail> existingDetails) {
        return existingDetails.stream()
                .mapToInt(SalesDetail::getXrow)
                .max()
                .orElse(0);
    }

    private Set<String> getRequestItems(List<SalesDetailItemRequest> items) {
        return items.stream()
                .map(SalesDetailItemRequest::getXitem)
                .collect(Collectors.toSet());
    }

    private void updateOrCreateSalesDetails(List<SalesDetailItemRequest> items, Map<String, SalesDetail> existingDetailMap, String invoiceNumber, Integer zid, int maxRowNumber) {
        for (SalesDetailItemRequest item : items) {
            SalesDetail detail = existingDetailMap.get(item.getXitem());
            if (detail != null) {
                updateSalesDetail(detail, item);
            } else {
                createNewSalesDetail(item, invoiceNumber, zid, ++maxRowNumber);
            }
        }
    }

    private void updateSalesDetail(SalesDetail detail, SalesDetailItemRequest item) {
        detail.setXqty(item.getXqty());
        detail.setXrate(item.getXrate());
        detail.setXlineamt(item.getXqty().multiply(item.getXrate()));
        detailRepository.save(detail);
    }

    private void createNewSalesDetail(SalesDetailItemRequest item, String invoiceNumber, Integer zid, int rowNumber) {
        SalesDetail newDetail = new SalesDetail();
        newDetail.setXinvoicenumber(invoiceNumber);
        newDetail.setZid(zid);
        newDetail.setXrow(rowNumber);
        newDetail.setXitem(item.getXitem());
        newDetail.setXqty(item.getXqty());
        newDetail.setXrate(item.getXrate());
        newDetail.setXlineamt(item.getXqty().multiply(item.getXrate()));
        detailRepository.save(newDetail);
    }

    private void deleteRemovedItems(List<SalesDetail> existingDetails, Set<String> requestItems) {
        for (SalesDetail existingDetail : existingDetails) {
            if (!requestItems.contains(existingDetail.getXitem())) {
                detailRepository.delete(existingDetail);
            }
        }
    }

    private void validateItemsExistInProductMaster(List<SalesDetailItemRequest> items, Integer zid) {
        for (SalesDetailItemRequest item : items) {
            boolean itemExists = productRepository.existsByZidAndXitem(zid, item.getXitem());
            if (!itemExists) {
                throw new IllegalArgumentException("Item " + item.getXitem() + " does not exist in the product master.");
            }
            if (item.getXqty().compareTo(BigDecimal.ZERO)<=0){
                throw new IllegalArgumentException("Item quantity can not be less than 0.");
            }
        }
    }

    @GetMapping("/by-filter/{zid}")
    public Page<HeaderXcusDto> getFilteredGrn(
            @PathVariable int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> status,
            @RequestParam Optional<String> xwh,
            @RequestParam String xtype,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> xcus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xinvoicenumber") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalStatus = status.orElse("");
        String allUser= user.orElse("");
        String finalXwh= xwh.orElse("");
        String finalFromDate=fromDate.orElse("");
        String finalToDate=toDate.orElse("");
        String finalXcus=xcus.orElse("");
        return salesService.getSalesByFilter(zid,allUser,finalStatus,finalXwh,finalFromDate,finalToDate,finalXcus,xtype,page, size, sortBy, ascending);
    }


    @GetMapping("/{zid}/{inv}")
    public ResponseEntity<?> getSalesData(@PathVariable int zid, @PathVariable String inv) {

        SalesHeaderDto dto = headerRepository.findHeaderWithCustomerName(zid, inv);

        if (dto  == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invoice not found with number: " + inv);
        }

        SalesHeader header = dto.getHeader();
        String xcus=dto.getXcus();
        String customerName = dto.getCustomerName();

        List<Object[]> detailsWithItems = productRepository.findDetailsWithInvoice(zid, inv);

        List<DetailResponse> detailResponses = detailsWithItems.stream()
                .map(row -> {
                    SalesDetail detail = (SalesDetail) row[0];
                    Product item = (Product) row[1];

                    DetailResponse detailResponse = new DetailResponse();
                    detailResponse.setXitem(detail.getXitem());
                    detailResponse.setXqty(detail.getXqty());
                    detailResponse.setXdesc(item.getXdesc());
                    detailResponse.setXrate(detail.getXrate());
                    detailResponse.setXlineamt(detail.getXlineamt());

                    return detailResponse;
                })
                .collect(Collectors.toList());

        HeaderResponse response = new HeaderResponse();
        response.setXinvoicenumber(header.getXinvoicenumber());
        response.setXref(header.getXref());
        response.setXcus(xcus);
        response.setXorg(customerName);
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        response.setXcus(header.getXcus());
        response.setXdate(header.getXdate());
        response.setDetails(detailResponses);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    public HeaderRequest confirmInvoice(@RequestBody ConfirmTrnDto confirmGrn) {
        int zid = confirmGrn.getZid();
        String zemail = confirmGrn.getZemail();
        String xgrnnum = confirmGrn.getXgrnnum();
        Date xdate = confirmGrn.getXdate();
        String xwh = confirmGrn.getXwh();
        int len = confirmGrn.getLen();

        return salesService.confirm(zid, zemail, xgrnnum, xdate, xwh, len);
    }


}