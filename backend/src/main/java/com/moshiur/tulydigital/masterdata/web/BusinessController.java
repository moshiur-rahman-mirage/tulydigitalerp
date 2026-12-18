package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.dto.BusinessRequestDto;
import com.moshiur.tulydigital.masterdata.service.BusinessService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/business")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping("/{zid}")
    public ResponseEntity<BusinessRequestDto> getBusinessById(@PathVariable Integer zid) {
        return businessService.getBusinessProfile(zid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping(value = "/{zid}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Business> updateBusiness(
            @PathVariable Integer zid,
            @RequestParam(required = false) String xname,
            @RequestParam(required = false) String xmadd,
            @RequestParam(required = false) String xtin,
            @RequestParam(required = false) String xbin,
            @RequestParam(required = false) String xcontactphone,
            @RequestParam(required = false) MultipartFile logo) {
        return businessService.updateBusinessProfile(zid, xname, xmadd, xtin, xbin, xcontactphone, logo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
