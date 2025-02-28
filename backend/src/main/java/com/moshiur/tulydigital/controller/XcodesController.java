package com.moshiur.tulydigital.controller;


import com.moshiur.tulydigital.id.XcodesId;
import com.moshiur.tulydigital.service.ChangeLogService;
import com.moshiur.tulydigital.service.XcodesService;
import com.moshiur.tulydigital.model.Xcodes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/xcodes")
public class XcodesController {

    private final XcodesService service;

    @Autowired
    private ChangeLogService changeLogService;

    public XcodesController(XcodesService service) {
        this.service = service;
    }

    @PostMapping
    @CacheEvict(value = "codes", allEntries = true)
    public ResponseEntity<?> createXcodes(@RequestBody Xcodes xcodes) {
        if (service.existsByZidAndXtypeAndXcode(xcodes.getZid(), xcodes.getXtype(),xcodes.getXcode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Validation failed: A code with the same type already exists.");
        }

        if (xcodes.getXcode()=="") {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Validation failed: Blank name is not accepted.");
        }
        Xcodes savedXcodes = service.save(xcodes);

        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "xcodes",
                xcodes.getXtype(),
                xcodes.getXcode(), // Row number for detail
                null, // Old data is null for POST
                xcodes
        );


        return ResponseEntity.ok(savedXcodes);
    }

    @PatchMapping
    public ResponseEntity<?> updateXcodes(
            @RequestParam Integer zid,
            @RequestParam String xtype,
            @RequestParam String xcode,
            @RequestBody Xcodes updatedXcodes) {

//        if (updatedXcodes.getXlong() == null || updatedXcodes.getXlong().isBlank()) {
//            return ResponseEntity.badRequest()
//                    .body("Validation failed: Name field is required.");
//        }

        XcodesId id = new XcodesId(zid, xtype, xcode);
        return service.findById(id)
                .map(existingXcodes -> {
                    // Ensure zid, xtype, and xcode remain unchanged
                    updatedXcodes.setZid(zid);
                    updatedXcodes.setXtype(xtype);
                    updatedXcodes.setXcode(xcode);


                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "xcodes",
                            updatedXcodes.getXtype(),
                            updatedXcodes.getXcode(), // Row number for detail
                            null, // Old data is null for POST
                            updatedXcodes
                    );

                    // Update the entity
                    return ResponseEntity.ok(service.save(updatedXcodes));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping
    @CacheEvict(value = "codes", allEntries = true)
    public ResponseEntity<Void> deleteXcodes(
            @RequestBody Xcodes xcodes) {
            int zid=xcodes.getZid();
            String xtype=xcodes.getXtype();
            String xcode=xcodes.getXcode();

        XcodesId id = new XcodesId(zid, xtype, xcode);

        if (service.findById(id).isPresent()) {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public List<Xcodes> searchXcodes(
            @RequestParam Integer zid,
            @RequestParam(required = false) String xtype,
            @RequestParam(required = false) String xcode) {
        return service.findXcodes(zid, xtype, xcode);
    }

    @GetMapping("/searchtext")
    public List<Xcodes> search(
            @RequestParam("zid") int zid,
            @RequestParam("xtype") String xtype,
            @RequestParam("searchText") String searchText
    ) {
        return service.searchByText(zid,xtype, searchText);

    }


    @GetMapping("/dropdownlist")
    public List<Xcodes> findByXtype(
            @RequestParam("xtype") String xtype
    ) {
        return service.findByXtype(xtype);

    }


    @GetMapping("/active")
    public List<Xcodes> findActiveXcodesByZidAndXtype(
            @RequestParam("zid") int zid,
            @RequestParam("xtype") String xtype
    ) {
        return service.findActiveXcodesByZidAndXtype(zid,xtype);

    }
}

