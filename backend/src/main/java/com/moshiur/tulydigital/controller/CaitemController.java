package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.id.CaitemId;
import com.moshiur.tulydigital.model.Caitem;
import com.moshiur.tulydigital.service.CaitemService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import com.moshiur.tulydigital.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class CaitemController extends BaseController<Caitem, CaitemId>{

    private final CaitemService caitemService;
    private final PrimaryKeyService primaryKeyService;
    @Autowired
    public CaitemController(CaitemService caitemService, PrimaryKeyService primaryKeyService) {
        this.caitemService = caitemService;
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping
    public ResponseEntity<Caitem> createItem(@RequestBody Caitem caitem) {
        Caitem createdItem = caitemService.createItem(caitem);
        return ResponseEntity.ok(createdItem);
    }

    @Override
    protected CommonService<Caitem, CaitemId> getService() {
        return caitemService;
    }


    @GetMapping("/search")
    public List<Caitem> search(
            @RequestParam("zid") int zid,
            @RequestParam("text") String searchText
    ) {
        return caitemService.searchByText(zid, searchText);

    }
}
