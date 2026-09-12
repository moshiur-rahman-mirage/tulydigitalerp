package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.BusinessRequestDto;
import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.service.BusinessService;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/business")
public class BusinessController {

    @Value("${file.server.path}")
    private String fileServerPath;


    private final BusinessService businessService;


    private final ChangeLogService changeLogService;

    public BusinessController(BusinessService businessService, ChangeLogService changeLogService) {
        this.businessService = businessService;
        this.changeLogService = changeLogService;
    }

    // GET endpoint remains the same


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
                        String imagePath = saveImageToFileServer(logo);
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

    private String saveImageToFileServer(MultipartFile logo) {
        try {
                String originalName = Paths.get(logo.getOriginalFilename() == null ? "upload" : logo.getOriginalFilename())
                    .getFileName().toString();
                String fileName = UUID.randomUUID() + "_" + originalName;
            Path filePath = Path.of(fileServerPath, fileName);
            Files.createDirectories(filePath.getParent());
            logo.transferTo(filePath);
            return filePath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }


}