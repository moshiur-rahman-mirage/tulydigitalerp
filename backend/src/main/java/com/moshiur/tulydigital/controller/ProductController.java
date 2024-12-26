package com.moshiur.tulydigital.controller;


import com.moshiur.tulydigital.dto.GrnItem;
import com.moshiur.tulydigital.dto.GrnRequest;
import com.moshiur.tulydigital.dto.ProductDTO;
import com.moshiur.tulydigital.id.CaitemId;
import com.moshiur.tulydigital.model.Caitem;
import com.moshiur.tulydigital.model.Pogrndetail;
import com.moshiur.tulydigital.model.Pogrnheader;
import com.moshiur.tulydigital.repository.CaitemRepository;
import com.moshiur.tulydigital.service.CaitemService;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PogrnHeaderService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/items")
public class ProductController extends BaseController<Caitem, CaitemId>{

    @Autowired
    private final PrimaryKeyService primaryKeyService;

    @Autowired
    private CaitemRepository caitemRepository;

    @Autowired
    private CaitemService service;
    public ProductController(PrimaryKeyService primaryKeyService) {
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createItem(@RequestBody ProductDTO products) {


        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(products.getZid(), "Product Code", "IC--", 6);

        // Create header object
        Caitem item = new Caitem();
        item.setZid(products.getZid());
        item.setXitem(generatedKey);
        item.setXdesc(products.getXdesc());
        item.setXunit(products.getXunit());
        item.setXunitpur(products.getXunitpur());
        item.setXgitem(products.getXgitem());
        item.setXcatitem(products.getXcatitem());
        item.setXcfpur(products.getXcfpur());


        caitemRepository.save(item);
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
            Caitem existsItem = caitemRepository.findByZidAndXitem(productDTO.getZid(), productDTO.getXitem());
            System.out.println(existsItem);
            if (existsItem == null) {
                System.out.println("3");
                throw new IllegalArgumentException("Item not found.");
            }

            // Check if the new xdesc is already in use by another item
            boolean isXdescUsed = caitemRepository.existsByXdescAndZidAndXitemNot(xdesc, productDTO.getZid(), productDTO.getXitem());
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
            caitemRepository.save(existsItem);

            // Return success message
            return ResponseEntity.ok(productDTO.getXitem());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating Product.");
        }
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

    @Override
    protected CommonService<Caitem, CaitemId> getService() {
        return service;
    }
}
