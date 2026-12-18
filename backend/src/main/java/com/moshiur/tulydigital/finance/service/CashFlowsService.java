package com.moshiur.tulydigital.finance.service;

import com.moshiur.tulydigital.finance.domain.CashFlow;
import com.moshiur.tulydigital.finance.repository.CashFlowRepository;
import com.moshiur.tulydigital.shared.dto.HeaderResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CashFlowsService {


    private final CashFlowRepository repository;

    public CashFlowsService(CashFlowRepository repository) {
        this.repository = repository;
    }

    public Page<HeaderResponse> generateReport(int zid, LocalDate startDate, LocalDate endDate,
                                               String partyId, String store,  String type,
                                               Pageable pageable) {
        // Assuming your repository now supports pagination by accepting a Pageable parameter.
        Page<Object[]> headersWithSupplier = repository.findHeadersByDateAndParty(
                zid, startDate, endDate, partyId, store, type, pageable
        );

        // Map the header results to HeaderResponse DTOs and fetch the details for each header.
        List<HeaderResponse> headerResponses = headersWithSupplier.stream()
                .map(result -> {
                    // Extract the header and supplier info from the query result
                    CashFlow header = (CashFlow) result[0];
                    String supplierName = (String) result[1];
                    String supplierAddress = (String) result[2];

                    HeaderResponse response = convertToHeaderResponse(header);
                    response.setXcusdesc(supplierName);
                    response.setXmadd(supplierAddress);


                    return response;
                })
                .collect(Collectors.toList());

        // Return a Page of HeaderResponse objects.
        return new PageImpl<>(headerResponses, pageable, headersWithSupplier.getTotalElements());
    }

    private HeaderResponse convertToHeaderResponse(CashFlow header) {
        HeaderResponse response = new HeaderResponse();

        if(header.getXsign()<0){
            response.setXlineamt(header.getXprime().negate());
        }else{
            response.setXlineamt(header.getXprime());
        }



        response.setXgrnnum(header.getXgrnnum());
        response.setXdate(header.getXdate());
        response.setXvoucher(header.getXvoucher());
        response.setXcus(header.getXcus());
        response.setXtypetrn(header.getXtypetrn());
        response.setXnote(header.getXnote());
        response.setXwh(header.getXwh());
        response.setZid(header.getZid());
        return response;
    }

}
