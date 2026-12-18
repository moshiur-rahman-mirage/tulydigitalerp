package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.masterdata.domain.Codes;
import com.moshiur.tulydigital.masterdata.domain.CodesId;
import com.moshiur.tulydigital.masterdata.service.CodesService;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/xcodes")
public class XcodesController {

    private final CodesService service;


    private final ChangeLogService changeLogService;

    public XcodesController(CodesService service, ChangeLogService changeLogService) {
        this.service = service;
        this.changeLogService = changeLogService;
    }

    @PostMapping
    @CacheEvict(value = "codes", allEntries = true)
    public ResponseEntity<?> createXcodes(@RequestBody Codes codes) {
        if (service.existsByZidAndXtypeAndXcode(codes.getZid(), codes.getXtype(), codes.getXcode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Validation failed: A code with the same type already exists.");
        }

        if (codes.getXcode()=="") {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Validation failed: Blank name is not accepted.");
        }
        Codes savedCodes = service.save(codes);

        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "codes",
                codes.getXtype(),
                codes.getXcode(), // Row number for detail
                null, // Old data is null for POST
                codes
        );


        return ResponseEntity.ok(savedCodes);
    }

    @PatchMapping
    public ResponseEntity<?> updateXcodes(
            @RequestParam Integer zid,
            @RequestParam String xtype,
            @RequestParam String xcode,
            @RequestBody Codes updatedCodes) {

        CodesId id = new CodesId(zid, xtype, xcode);
        return service.findById(id)
                .map(existingCodes -> {
                    // Ensure zid, xtype, and xcode remain unchanged
                    updatedCodes.setZid(zid);
                    updatedCodes.setXtype(xtype);
                    updatedCodes.setXcode(xcode);


                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "xcodes",
                            updatedCodes.getXtype(),
                            updatedCodes.getXcode(), // Row number for detail
                            null, // Old data is null for POST
                            updatedCodes
                    );

                    // Update the entity
                    return ResponseEntity.ok(service.save(updatedCodes));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping
    @CacheEvict(value = "codes", allEntries = true)
    public ResponseEntity<Void> deleteXcodes(
            @RequestBody Codes codes) {
            int zid= codes.getZid();
            String xtype= codes.getXtype();
            String xcode= codes.getXcode();

        CodesId id = new CodesId(zid, xtype, xcode);

        if (service.findById(id).isPresent()) {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public List<Codes> searchXcodes(
            @RequestParam Integer zid,
            @RequestParam(required = false) String xtype,
            @RequestParam(required = false) String xcode) {
        return service.findXcodes(zid, xtype, xcode);
    }

    @GetMapping("/searchtext")
    public List<Codes> search(
            @RequestParam("zid") int zid,
            @RequestParam("xtype") String xtype,
            @RequestParam("searchText") String searchText
    ) {
        return service.searchByText(zid,xtype, searchText);

    }


    @GetMapping("/dropdownlist")
    public List<Codes> findByXtype(
            @RequestParam("xtype") String xtype
    ) {
        return service.findByXtype(xtype);

    }


    @GetMapping("/active")
    public List<Codes> findActiveXcodesByZidAndXtype(
            @RequestParam("zid") int zid,
            @RequestParam("xtype") String xtype
    ) {
        return service.findActiveXcodesByZidAndXtype(zid,xtype);

    }
}

