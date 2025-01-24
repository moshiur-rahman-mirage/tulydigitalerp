package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.model.Zbusiness;
import com.moshiur.tulydigital.service.ZbusinessService;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zbusiness")
public class ZbusinessController {

    @Autowired
    private ZbusinessService zbusinessService;

    @Autowired
    private ChangeLogService changeLogService;

    /**
     * Retrieves all Zbusinesses.
     *
     * @return A list of all Zbusinesses.
     */
    @GetMapping
    public List<Zbusiness> getAllZbusinesses() {
        return zbusinessService.getAllZbusinesses();
    }

    /**
     * Retrieves a specific Zbusiness by its ID.
     *
     * @param id The ID of the Zbusiness.
     * @return ResponseEntity with the Zbusiness or a not found error.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Zbusiness> getZbusinessById(@PathVariable Integer id) {
        return zbusinessService.getZbusinessById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new Zbusiness.
     *
     * @param zbusiness The request body containing Zbusiness details.
     * @return The created Zbusiness.
     */
    @PostMapping
    public Zbusiness createZbusiness(@RequestBody Zbusiness zbusiness) {
        Zbusiness createdZbusiness = zbusinessService.createZbusiness(zbusiness);

        // Log the creation of the Zbusiness
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "zbusiness",
                createdZbusiness.getZid()+"",
                null, // No row for header
                null, // Old data is null for POST
                createdZbusiness
        );

        return createdZbusiness;
    }

    /**
     * Updates an existing Zbusiness.
     *
     * @param id              The ID of the Zbusiness to update.
     * @param updatedZbusiness The request body containing updated Zbusiness details.
     * @return ResponseEntity with the updated Zbusiness or a not found error.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Zbusiness> updateZbusiness(
            @PathVariable Integer id,
            @RequestBody Zbusiness updatedZbusiness) {
        return zbusinessService.getZbusinessById(id)
                .map(existingZbusiness -> {
                    // Log the old data before updating
                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "zbusiness",
                            id.toString(),
                            null, // No row for header
                            existingZbusiness, // Old data
                            updatedZbusiness // New data
                    );

                    // Update the Zbusiness
                    Zbusiness zbusiness = zbusinessService.updateZbusiness(id, updatedZbusiness);
                    return ResponseEntity.ok(zbusiness);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes an existing Zbusiness.
     *
     * @param id The ID of the Zbusiness to delete.
     * @return ResponseEntity with no content or a not found error.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZbusiness(@PathVariable Integer id) {
        return zbusinessService.getZbusinessById(id)
                .map(existingZbusiness -> {
                    // Log the deletion of the Zbusiness
                    changeLogService.logChanges(
                            "current_user", // Replace with actual user ID
                            "zbusiness",
                            id.toString(),
                            null, // No row for header
                            existingZbusiness, // Old data
                            null // New data is null for DELETE
                    );

                    // Delete the Zbusiness
                    zbusinessService.deleteZbusiness(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}