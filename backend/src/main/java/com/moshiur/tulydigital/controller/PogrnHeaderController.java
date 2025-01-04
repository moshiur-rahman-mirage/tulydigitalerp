package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.dto.GrnRequest;
import com.moshiur.tulydigital.dto.PogrnheaderXcusdto;
import com.moshiur.tulydigital.id.PogrnHeaderId;
import com.moshiur.tulydigital.model.Pogrnheader;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PogrnHeaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pogrnheader")
public class PogrnHeaderController extends BaseController<Pogrnheader,PogrnHeaderId>{

    @Autowired
    private PogrnHeaderService service;


    @Override
    protected CommonService<Pogrnheader, PogrnHeaderId> getService() {
        return service;
    }
    @GetMapping("/{zid}/{xgrnnum}")
    public ResponseEntity<Pogrnheader> getByZidAndXgrnnum(@PathVariable int zid, @PathVariable String xgrnnum) {
        Optional<Pogrnheader> entity = service.getByZidAndXgrnnum(zid, xgrnnum);
        return entity.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }



    @GetMapping("/grnlist")
    public Page<PogrnheaderXcusdto> getAllGrn(
            @RequestParam int zid,
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> superior,
            @RequestParam Optional<String> status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xgrnnum") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalSuperior = superior.orElse("");
        String finalStatus = status.orElse("");
        String allUser= user.orElse("");
        return service.getAllGrn(zid,allUser,finalSuperior,finalStatus,page, size, sortBy, ascending);
    }





    @PostMapping
    public ResponseEntity<Pogrnheader> createItem(@RequestBody Pogrnheader pogrnheader) {
        Pogrnheader createdGrn = service.createGrn(pogrnheader);
        return ResponseEntity.ok(createdGrn);
    }



    @DeleteMapping("/{zid}/{xgrnnum}")
    public ResponseEntity<Void> deleteXgrnnum(
            @PathVariable int zid,
            @PathVariable String xgrnnum) {
        PogrnHeaderId id = new PogrnHeaderId(zid, xgrnnum);
        service.deleteGrn(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<PogrnheaderXcusdto> search(
            @RequestParam("zid") int zid,
            @RequestParam("text") String searchText
    ) {
        return service.searchByText(zid, searchText);
    }






}
