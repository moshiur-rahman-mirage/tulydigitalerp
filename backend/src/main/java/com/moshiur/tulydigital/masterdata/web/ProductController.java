package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.domain.ProductId;
import com.moshiur.tulydigital.masterdata.dto.ProductDTO;
import com.moshiur.tulydigital.masterdata.service.MasterDataSearchService;
import com.moshiur.tulydigital.masterdata.service.ProductService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/items")
public class ProductController extends BaseController<Product, ProductId> {

    private final ProductService service;
    private final MasterDataSearchService searchService;

    public ProductController(ProductService service, MasterDataSearchService searchService) {
        this.service = service;
        this.searchService = searchService;
    }

    @Override
    protected CommonService<Product, ProductId> getService() {
        return service;
    }

    /** Errors are returned as plain text, as this endpoint always has. */
    @DeleteMapping
    public ResponseEntity<String> deleteItem(@PathVariable String item) {
        try {
            service.deleteProduct(item);
            return ResponseEntity.ok("Product deleted successfully.");
        } catch (BusinessRuleException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable String id) {
        return service.findProduct(CurrentUser.zid(), id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found"));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createItem(@RequestBody ProductDTO products) {
        return ResponseEntity.ok(new ApiResponse(service.createProduct(products), "Product Created Successfully"));
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse> updateItem(@RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(new ApiResponse(service.updateItem(productDTO), "Product Updated Successfully"));
    }

    /** Creates the product when no item code is given, otherwise updates it. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<ApiResponse> createOrUpdate(@RequestBody ProductDTO productDTO) {
        String xitem = productDTO.getXitem();
        return xitem == null || xitem.isEmpty() ? createItem(productDTO) : updateItem(productDTO);
    }

    @GetMapping("/filteredItem")
    public Page<ProductDTO> getFilteredItem(
            @RequestParam Optional<String> xgitem,
            @RequestParam Optional<String> xcatitem,
            @RequestParam Optional<String> xitem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xitem") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {
        return service.getAllFilteredItem(CurrentUser.zid(), xgitem.orElse(""), xcatitem.orElse(""), xitem.orElse(""),
                page, size, sortBy, ascending);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchItems(@RequestParam("query") String query) {
        return ResponseEntity.ok(searchService.searchProducts(CurrentUser.zid(), query));
    }

    @GetMapping("/cache/check")
    public ResponseEntity<Object> checkCache() {
        return ResponseEntity.ok(searchService.cachedItems(CurrentUser.zid()));
    }
}
