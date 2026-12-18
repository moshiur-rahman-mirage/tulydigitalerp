package com.moshiur.tulydigital.masterdata.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.dto.PartyDTO;
import com.moshiur.tulydigital.masterdata.domain.PartyId;
import com.moshiur.tulydigital.masterdata.repository.PartyRepository;
import com.moshiur.tulydigital.masterdata.service.PartyService;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequestMapping("api/parties")
@RestController
public class PartyController extends BaseController<Party, PartyId> {

    private static final Logger log = LoggerFactory.getLogger(PartyController.class);


    private final PartyRepository repository;


    private final PartyService service;


    private final ChangeLogService changeLogService;

    public PartyController(PartyRepository repository, PartyService service, ChangeLogService changeLogService) {
        this.repository = repository;
        this.service = service;
        this.changeLogService = changeLogService;
    }

    /**
     * Creates a new Party (Supplier or Customer).
     *
     * @param partyDTO The request containing Party details.
     * @return ResponseEntity with the generated Party code or an error message.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createParty(@RequestBody PartyDTO partyDTO) {
        // Validate the Party type
        if (partyDTO.getXtype() == null || (!partyDTO.getXtype().equals("Supplier") && !partyDTO.getXtype().equals("Customer"))) {
            return ResponseEntity.badRequest().body(new ApiResponse(partyDTO.getXcus(), "Invalid Party type. Must be 'Supplier' or 'Customer'."));
        }

        // Generate a unique Party code
        String prefix = partyDTO.getXtype().equals("Supplier") ? "SUP-" : "CUS-";
        String generatedKey = service.generateTransactionNumber("party", "xcus", prefix, 6);

        // Create and save the Party
        Party party = createPartyFromDto(partyDTO, generatedKey);
        repository.save(party);

        // Log the creation of the Party
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "party",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                party
        );

        // Return the generated Party code
        return ResponseEntity.ok(generatedKey);
    }

    /**
     * Updates an existing Party.
     *
     * @param partyDTO The request containing updated Party details.
     * @return ResponseEntity with the Party code or an error message.
     */
    @PostMapping("/update")
    public ResponseEntity<?> updateParty(@RequestBody PartyDTO partyDTO) {
        try {
            String xcus = partyDTO.getXcus();

            // Validate the request
            if (xcus == null || xcus.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(partyDTO.getXcus(),"Party Code is required for update."));
            }

            // Fetch the existing Party
            Party existingParty = repository.findByZidAndXcus(partyDTO.getZid(), xcus);
            if (existingParty == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(partyDTO.getXcus(),"Party not found."));
            }

            // Check if the new organization name is already in use by another Party
            boolean isXorgUsed = repository.existsByXorgAndXtypeAndZidAndXcusNot(partyDTO.getXorg(), partyDTO.getXtype(), partyDTO.getZid(), xcus);
            if (isXorgUsed) {
                return ResponseEntity.badRequest().body(new ApiResponse(partyDTO.getXcus(),"The provided organization name is already in use by another party."));
            }

            // Log the old data before updating
            changeLogService.logChanges(
                    "current_user", // Replace with actual user ID
                    "party",
                    xcus,
                    null, // No row for header
                    existingParty, // Old data
                    partyDTO // New data
            );

            // Update the Party fields
            updatePartyFromDto(existingParty, partyDTO);
            repository.save(existingParty);

            // Return the Party code
            return ResponseEntity.ok(xcus);
        } catch (Exception ex) {
            log.error("Failed to save party {}", partyDTO.getXcus(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(partyDTO.getXcus(),"An error occurred while updating Party."));
        }
    }

    /**
     * Creates or updates a Party based on the presence of a Party code.
     *
     * @param partyDTO The request containing Party details.
     * @return ResponseEntity with the Party code or an error message.
     */
    @PostMapping("/createOrUpdate")
    @CacheEvict(value = "party", allEntries = true)
    public ResponseEntity<?> createOrUpdate(@RequestBody PartyDTO partyDTO) {
        String xcus = partyDTO.getXcus();

        // If Party code is not provided, create a new Party
        if (xcus == null || xcus.isEmpty()) {
            return createParty(partyDTO);
        } else {
            // Otherwise, update the existing Party
            return updateParty(partyDTO);
        }
    }

    /**
     * Retrieves a paginated list of filtered Parties.
     *
     * @param zid       The zone ID.
     * @param xtype     Optional Party type filter (Supplier or Customer).
     * @param xcus      Optional Party code filter.
     * @param page      The page number (default: 0).
     * @param size      The page size (default: 10).
     * @param sortBy    The field to sort by (default: "xcus").
     * @param ascending Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Parties.
     */
    @GetMapping("/filteredCus/{xtype}/{zid}")
    public Page<PartyDTO> getFilteredItem(
            @PathVariable int zid,
            @PathVariable Optional<String> xtype,
            @RequestParam Optional<String> xcus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xcus") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String finalXtype = xtype.orElse("");
        String finalXcus = xcus.orElse("");

        return service.getAllFilteredCus(zid, finalXtype, finalXcus, page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<Party, PartyId> getService() {
        return service;
    }

    /**
     * Creates a Party entity from the DTO.
     *
     * @param partyDTO     The request containing Party details.
     * @param generatedKey The generated Party code.
     * @return The created Party entity.
     */
    private Party createPartyFromDto(PartyDTO partyDTO, String generatedKey) {
        Party party = new Party();
        party.setZid(partyDTO.getZid());
        party.setXcus(generatedKey);
        party.setXorg(partyDTO.getXorg());
        party.setXmadd(partyDTO.getXmadd());
        party.setXphone(partyDTO.getXphone());
        party.setXtype(partyDTO.getXtype());
        party.setXgtype(partyDTO.getXgtype());
        party.setXemail(partyDTO.getXemail());
        party.setXcontact(partyDTO.getXcontact());
        party.setXcontactmobile(partyDTO.getXcontactmobile());
        return party;
    }

    /**
     * Updates an existing Party entity from the DTO.
     *
     * @param party    The existing Party entity.
     * @param partyDTO The request containing updated Party details.
     */
    private void updatePartyFromDto(Party party, PartyDTO partyDTO) {
        party.setXorg(partyDTO.getXorg());
        party.setXmadd(partyDTO.getXmadd());
        party.setXphone(partyDTO.getXphone());
        party.setXtype(partyDTO.getXtype());
        party.setXgtype(partyDTO.getXgtype());
        party.setXemail(partyDTO.getXemail());
        party.setXcontact(partyDTO.getXcontact());
        party.setXcontactmobile(partyDTO.getXcontactmobile());
    }


    @GetMapping("/search/{type}")
    public ResponseEntity<List<Party>> searchItems(
            @PathVariable("type") String type,
            @RequestParam("query") String query) {
        List<Party> allItems;
        if (type.equals("Customer")) {
            allItems = service.getAllCustomer(type);
        } else {
            allItems = service.getAllSupplier(type);
        }

        String lowerQuery = query.toLowerCase();

        List<Party> filteredItems = new ArrayList<>();

        for (Party party : allItems) {
            if ((String.valueOf(party.getXorg()).toLowerCase().contains(lowerQuery)
                    ||party.getXmadd().toLowerCase().contains(lowerQuery)
                    ||party.getXcus().toLowerCase().contains(lowerQuery)
                    ||party.getXcontact().toLowerCase().contains(lowerQuery)) && party.getXtype().equals(type)) {
                filteredItems.add(party);
            }
        }

        return ResponseEntity.ok(filteredItems);
    }


}