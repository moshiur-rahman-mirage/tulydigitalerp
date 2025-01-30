package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.service.BusinessService;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business")
public class BusinessController {

    @Autowired
    private BusinessService businessService;

    @Autowired
    private ChangeLogService changeLogService;

    /**
     * Retrieves all Zbusinesses.
     *
     * @return A list of all Zbusinesses.
     */
    @GetMapping
    public List<Business> getAllZbusinesses() {
        return businessService.getAllZbusinesses();
    }

    /**
     * Retrieves a specific Business by its ID.
     *
     * @param id The ID of the Business.
     * @return ResponseEntity with the Business or a not found error.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Business> getZbusinessById(@PathVariable Integer id) {
        return businessService.getBusinessById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new Business.
     *
     * @param business The request body containing Business details.
     * @return The created Business.
     */
//    @PostMapping
    public Business createBusiness(@RequestBody Business business) {
        Business createdBusiness = businessService.createZbusiness(business);

        // Log the creation of the Business
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "business",
                createdBusiness.getZid()+"",
                null, // No row for header
                null, // Old data is null for POST
                createdBusiness
        );

        return createdBusiness;
    }

    /**
     * Updates an existing Business.
     *
     * @param id              The ID of the Business to update.
     * @param updatedBusiness The request body containing updated Business details.
     * @return ResponseEntity with the updated Business or a not found error.
     */
    @PatchMapping("{id}")
    public ResponseEntity<Business> updateZbusiness(
            @PathVariable Integer id,
            @RequestBody Business updatedBusiness) {
        return businessService.getBusinessById(id)
                .map(existingBusiness -> {
                    // Log the old data before updating
                    changeLogService.logChanges(
                            "current_user",
                            "business",
                            id.toString(),
                            null,
                            existingBusiness,
                            updatedBusiness
                    );

                    // Update the Business
                    Business business = businessService.updateZbusiness(id, updatedBusiness);
                    return ResponseEntity.ok(business);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes an existing Business.
     *
     * @param id The ID of the Business to delete.
     * @return ResponseEntity with no content or a not found error.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZbusiness(@PathVariable Integer id) {
        return businessService.getBusinessById(id)
                .map(existingBusiness -> {
                    // Log the deletion of the Business
                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "zbusiness",
                            id.toString(),
                            null, // No row for header
                            existingBusiness, // Old data
                            null // New data is null for DELETE
                    );

                    // Delete the Business
                    businessService.deleteZbusiness(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}