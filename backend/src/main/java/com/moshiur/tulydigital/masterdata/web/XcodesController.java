package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.masterdata.domain.Codes;
import com.moshiur.tulydigital.masterdata.service.CodesService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/xcodes")
public class XcodesController {

    private final CodesService service;

    public XcodesController(CodesService service) {
        this.service = service;
    }

    /** Validation errors are returned as plain text, as this endpoint always has. */
    @PostMapping
    public ResponseEntity<?> createXcodes(@RequestBody Codes codes) {
        try {
            return ResponseEntity.ok(service.createCode(codes));
        } catch (BusinessRuleException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping
    public ResponseEntity<Codes> updateXcodes(
            @RequestParam Integer zid,
            @RequestParam String xtype,
            @RequestParam String xcode,
            @RequestBody Codes updatedCodes) {
        return service.updateCode(zid, xtype, xcode, updatedCodes)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteXcodes(@RequestBody Codes codes) {
        return service.deleteCode(codes) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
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
            @RequestParam("searchText") String searchText) {
        return service.searchByText(zid, xtype, searchText);
    }

    @GetMapping("/dropdownlist")
    public List<Codes> findByXtype(@RequestParam("xtype") String xtype) {
        return service.findByXtype(xtype);
    }

    @GetMapping("/active")
    public List<Codes> findActiveXcodesByZidAndXtype(@RequestParam("zid") int zid, @RequestParam("xtype") String xtype) {
        return service.findActiveXcodesByZidAndXtype(zid, xtype);
    }
}
