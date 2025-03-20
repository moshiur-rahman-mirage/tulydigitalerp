package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.jwt.SecurityConfig;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.abac.AuthorizationService;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.repository.UserRepository;
import com.moshiur.tulydigital.service.ProductService;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private UserRepository userRepository;


    private final ChangeLogService changeLogService;

    public ProductController(ProductRepository productRepository, CacheManager cacheManager, ProductService service, ChangeLogService changeLogService) {
        this.productRepository = productRepository;
        this.cacheManager = cacheManager;
        this.service = service;
        this.changeLogService = changeLogService;
    }




    @GetMapping("/{zid}/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Integer zid, @PathVariable String id) {
//        User user = userRepository.findByZemail("1001"); // Ensure this correctly fetches the user
//
//        if (user == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
//        }

        if (!authorizationService.hasPermission( authorizationService.getCurrentUserRole(), "PRODUCTS", "view")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied Because of ABAC");
        }

        Product product = productRepository.findByZidAndXitem(zid, id);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }

        return ResponseEntity.ok(product);
    }


    /**
     * Creates a new Product.
     *
     * @param products The request body containing Product details.
     * @return ResponseEntity with the generated Product code or an error message.
     */
    @PostMapping("/create")
    @CacheEvict(value = "items", allEntries = true)
    public ResponseEntity<String> createItem(@RequestBody ProductDTO products) {

//
//        User user = userRepository.findByZemail("1001"); // Ensure this correctly fetches the user
//
//        if (user == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
//        }
//
        if (!authorizationService.hasPermission(authorizationService.getCurrentUserRole(), "PRODUCTS", "add")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied Because of ABAC");
        }



        // Generate a unique Product code
        String generatedKey = service.generateTransactionNumber("product", "xitem", "1", 4);

        // Create and save the Product
        Product item = new Product();
        item.setZid(products.getZid());
        item.setXitem(generatedKey);
        item.setXdesc(products.getXdesc());
        item.setXunit(products.getXunit());
        item.setXunitpur(products.getXunitpur());
        item.setXgitem(products.getXgitem());
        item.setXcatitem(products.getXcatitem());
        item.setXcfpur(products.getXcfpur());

        productRepository.save(item);

        // Log the creation of the Product
        changeLogService.logChanges(
                SecurityConfig.getCurrentUsername(), // Replace with actual user ID
                "product",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                item
        );

        return ResponseEntity.ok(generatedKey);
    }

    /**
     * Updates an existing Product.
     *
     * @param productDTO The request body containing updated Product details.
     * @return ResponseEntity with the Product code or an error message.
     */
    @PostMapping("/update")
    @CacheEvict(value = "items", allEntries = true)
    public ResponseEntity<String> updateItem(@RequestBody ProductDTO productDTO) {
        try {
            String xitem = productDTO.getXitem();
            String xdesc = productDTO.getXdesc();

            // Validate the request
            if (xitem == null || xitem.isEmpty()) {
                throw new IllegalArgumentException("Product Code is required for update.");
            }
            if (xdesc == null || xdesc.isEmpty()) {
                throw new IllegalArgumentException("Description (xdesc) is required.");
            }

            // Fetch the existing Product
            Product existsItem = productRepository.findByZidAndXitem(productDTO.getZid(), productDTO.getXitem());
            if (existsItem == null) {
                throw new IllegalArgumentException("Item not found.");
            }

            // Check if the new description is already in use by another Product
            boolean isXdescUsed = productRepository.existsByXdescAndZidAndXitemNot(xdesc, productDTO.getZid(), productDTO.getXitem());
            if (isXdescUsed) {
                throw new IllegalArgumentException("The provided xdesc is already in use by another item.");
            }

            // Log the old data before updating
            changeLogService.logChanges(
                    SecurityConfig.getCurrentUsername(), // Replace with actual user ID
                    "product",
                    xitem,
                    null, // No row for header
                    existsItem, // Old data
                    productDTO // New data
            );

            // Update Product fields
            existsItem.setXdesc(productDTO.getXdesc());
            existsItem.setXgitem(productDTO.getXgitem());
            existsItem.setXcatitem(productDTO.getXcatitem());
            existsItem.setXunitpur(productDTO.getXunitpur());
            existsItem.setXunit(productDTO.getXunit());
            existsItem.setXcfpur(productDTO.getXcfpur());

            // Save the updated Product
            productRepository.save(existsItem);

            // Return success message
            return ResponseEntity.ok(productDTO.getXitem());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating Product.");
        }
    }


    /**
     * Creates or updates a Product based on the presence of a Product code.
     *
     * @param productDTO The request body containing Product details.
     * @return ResponseEntity with the Product code or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody ProductDTO productDTO) {
        String xitem = productDTO.getXitem();

        if (xitem == null || xitem.isEmpty()) {
            return createItem(productDTO);
        } else {
            return updateItem(productDTO);
        }
    }

    /**
     * Retrieves a paginated list of filtered Products.
     *
     * @param zid        The zone ID.
     * @param xgitem     Optional group item filter.
     * @param xcatitem   Optional category item filter.
     * @param xitem      Optional item code filter.
     * @param page       The page number (default: 0).
     * @param size       The page size (default: 10).
     * @param sortBy     The field to sort by (default: "xitem").
     * @param ascending  Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Products.
     */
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