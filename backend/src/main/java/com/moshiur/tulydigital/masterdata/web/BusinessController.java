package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.dto.BusinessRequestDto;
import com.moshiur.tulydigital.masterdata.service.BusinessService;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.storage.FileStorage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/business")
public class BusinessController {

    private final BusinessService businessService;


    private final ChangeLogService changeLogService;
    private final FileStorage fileStorage;

    public BusinessController(BusinessService businessService, ChangeLogService changeLogService,
                              FileStorage fileStorage) {
        this.businessService = businessService;
        this.changeLogService = changeLogService;
        this.fileStorage = fileStorage;
    }


    @GetMapping("/{zid}")
    public ResponseEntity<BusinessRequestDto> getBusinessById(@PathVariable Integer zid) {
        return businessService.getBusinessById(zid)
                .map(business -> {
                    String imageUrl = business.getXimage() != null
                            ? "/api/images/" + Paths.get(business.getXimage()).getFileName().toString()
                            : null;
                    return ResponseEntity.ok(new BusinessRequestDto(business, imageUrl));
                })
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

        return businessService.getBusinessById(zid)
                .map(existingBusiness -> {
                    // Log changes before updating
                    Business originalBusiness = new Business(existingBusiness); // Create copy for logging

                    if (xname != null) existingBusiness.setXname(xname);
                    if (xmadd != null) existingBusiness.setXmadd(xmadd);
                    if (xtin != null) existingBusiness.setXtin(xtin);
                    if (xbin != null) existingBusiness.setXbin(xbin);
                    if (xcontactphone != null) existingBusiness.setXcontactphone(xcontactphone);

                    if (logo != null && !logo.isEmpty()) {
                        String imagePath = saveImage(logo);
                        existingBusiness.setXimage(imagePath);
                    }

                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "business",
                            zid.toString(),
                            null, // No row for header
                            originalBusiness, // Old data
                            existingBusiness // New data
                    );

                    Business updatedBusiness = businessService.updateZbusiness(zid,existingBusiness);
                    return ResponseEntity.ok(updatedBusiness);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private String saveImage(MultipartFile logo) {
        try {
            return fileStorage.upload(logo).key();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }


}