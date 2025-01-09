package com.moshiur.tulydigital.controller;


import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.id.ProductId;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.service.ProductService;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/items")
public class ProductController extends BaseController<Product, ProductId>{

    @Autowired
    private final PrimaryKeyService primaryKeyService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService service;
    public ProductController(PrimaryKeyService primaryKeyService) {
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createItem(@RequestBody ProductDTO products) {


//        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(products.getZid(), "Product Code", "IC--", 6);
        String generatedKey=service.generateTransactionNumber("product","xitem","1",4);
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
        return ResponseEntity.ok(generatedKey);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateItem(@RequestBody ProductDTO productDTO) {
        try {
            System.out.println("Updating item");

            String xitem = productDTO.getXitem();
            String xdesc = productDTO.getXdesc();

            if (xitem == null || xitem.isEmpty()) {
                System.out.println("1");
                throw new IllegalArgumentException("Product Code is required for update.");
            }

            if (xdesc == null || xdesc.isEmpty()) {
                System.out.println("2");
                throw new IllegalArgumentException("Description (xdesc) is required.");
            }

            // Fetch the existing item
            Product existsItem = productRepository.findByZidAndXitem(productDTO.getZid(), productDTO.getXitem());
            System.out.println(existsItem);
            if (existsItem == null) {
                System.out.println("3");
                throw new IllegalArgumentException("Item not found.");
            }

            // Check if the new xdesc is already in use by another item
            boolean isXdescUsed = productRepository.existsByXdescAndZidAndXitemNot(xdesc, productDTO.getZid(), productDTO.getXitem());
            if (isXdescUsed) {
                System.out.println("4");
                throw new IllegalArgumentException("The provided xdesc is already in use by another item.");
            }

            // Update item fields
            existsItem.setXdesc(productDTO.getXdesc());
            existsItem.setXgitem(productDTO.getXgitem());
            existsItem.setXcatitem(productDTO.getXcatitem());
            existsItem.setXunitpur(productDTO.getXunitpur());
            existsItem.setXunit(productDTO.getXunit());
            existsItem.setXcfpur(productDTO.getXcfpur());

            // Save the updated item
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


    @GetMapping("/search")
    public List<Product> search(
            @RequestParam("zid") int zid,
            @RequestParam("text") String searchText
    ) {
        return service.searchByText(zid, searchText);

    }


    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody ProductDTO productDTO){
        System.out.println(productDTO.toString());
        String xitem = productDTO.getXitem();

        if (xitem == null || xitem.isEmpty()) {
            return createItem(productDTO);
        }else{
            return updateItem(productDTO);
        }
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


        return service.getAllFilteredItem(zid,finalGitem,finalCatitem,finalItem,page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<Product, ProductId> getService() {
        return service;
    }
}
