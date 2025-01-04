package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.service.CaitemService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import com.moshiur.tulydigital.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class CaitemController extends BaseController<Product, ProductId>{

    private final CaitemService caitemService;
    private final PrimaryKeyService primaryKeyService;
    @Autowired
    public CaitemController(CaitemService caitemService, PrimaryKeyService primaryKeyService) {
        this.caitemService = caitemService;
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping
    public ResponseEntity<Product> createItem(@RequestBody Product product) {
        Product createdItem = caitemService.createItem(product);
        return ResponseEntity.ok(createdItem);
    }

    @Override
    protected CommonService<Product, ProductId> getService() {
        return caitemService;
    }


    @GetMapping("/search")
    public List<Product> search(
            @RequestParam("zid") int zid,
            @RequestParam("text") String searchText
    ) {
        return caitemService.searchByText(zid, searchText);

    }

    @GetMapping("/filteredItem/{zid}")
    public Page<ProductDTO> getFilteredItem(
            @PathVariable int zid,
            @RequestParam Optional<String> xgitem,
            @RequestParam Optional<String> xcatitem,
            @RequestParam Optional<String> xitem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xitem") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalGitem = xgitem.orElse("");
        String finalCatitem = xcatitem.orElse("");
        String finalItem= xitem.orElse("");


        return caitemService.getAllFilteredItem(zid,finalGitem,finalCatitem,finalItem,page, size, sortBy, ascending);
    }





}
