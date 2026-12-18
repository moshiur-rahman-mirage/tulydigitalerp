package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.dto.ProductDTO;
import com.moshiur.tulydigital.masterdata.domain.ProductId;
import com.moshiur.tulydigital.masterdata.repository.ProductRepository;
import com.moshiur.tulydigital.masterdata.service.ProductService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/items")
public class ProductController extends BaseController<Product, ProductId> {


    private final ProductRepository productRepository;

    private final CacheManager cacheManager;

    private final ProductService service;


    private final ChangeLogService changeLogService;

    public ProductController(ProductRepository productRepository, CacheManager cacheManager, ProductService service, ChangeLogService changeLogService) {
        this.productRepository = productRepository;
        this.cacheManager = cacheManager;
        this.service = service;
        this.changeLogService = changeLogService;
    }


    @DeleteMapping
    public ResponseEntity<String> deleteItem(@PathVariable String item){
        return service.deleteProduct(item);
    }




    @GetMapping("/{zid}/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Integer zid, @PathVariable String id) {
        Product product = productRepository.findByZidAndXitem(zid, id);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }
        return ResponseEntity.ok(product);
    }




    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createItem(@RequestBody ProductDTO products) {
        return service.createProduct(products);
    }


    @PutMapping("/update")
    public ResponseEntity<ApiResponse> updateItem(@RequestBody ProductDTO productDTO) {
            return service.updateItem(productDTO);
    }



    @PostMapping("/createOrUpdate")
    public ResponseEntity<ApiResponse> createOrUpdate(@RequestBody ProductDTO productDTO) {
        String xitem = productDTO.getXitem();

        if (xitem == null || xitem.isEmpty()) {
            return createItem(productDTO);
        } else {
            return updateItem(productDTO);
        }
    }




    @GetMapping("/filteredItem/{zid}")
    public Page<ProductDTO> getFilteredItem(
            @PathVariable Integer zid,
            @RequestParam Optional<String> xgitem,
            @RequestParam Optional<String> xcatitem,
            @RequestParam Optional<String> xitem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xitem") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {


        String finalGitem = xgitem.orElse("");
        String finalCatitem = xcatitem.orElse("");
        String finalItem = xitem.orElse("");

        return service.getAllFilteredItem(zid, finalGitem, finalCatitem, finalItem, page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<Product, ProductId> getService() {
        return service;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchItems(@RequestParam("query") String query) {
        List<Product> allItems = service.getAllItems();  // This will be cached
        String lowerQuery = query.toLowerCase();

        List<Product> filteredItems = allItems.stream()
                .filter(item ->
                        String.valueOf(item.getXitem()).toLowerCase().contains(lowerQuery)
                                || item.getXdesc().toLowerCase().contains(lowerQuery)
                )
                .collect(Collectors.toList());

        return ResponseEntity.ok(filteredItems);
    }

    @GetMapping("/cache/check")
    public ResponseEntity<Object> checkCache() {
        Object cachedValue = cacheManager.getCache("items").get("all");
        return ResponseEntity.ok(cachedValue);
    }



}