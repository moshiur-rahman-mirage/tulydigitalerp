package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.PartyDTO;

import com.moshiur.tulydigital.id.PartyId;
import com.moshiur.tulydigital.model.ApiError;
import com.moshiur.tulydigital.model.Party;
import com.moshiur.tulydigital.repository.CacusRepository;
import com.moshiur.tulydigital.service.CacusService;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/parties")
public class PartyController  extends BaseController<Party, PartyId> {

    @Autowired
    private final PrimaryKeyService primaryKeyService;

    @Autowired
    private CacusRepository repository;

    @Autowired
    private CacusService service;

    public PartyController(PrimaryKeyService primaryKeyService) {
        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createParty(@RequestBody PartyDTO partyDTO) {
        String type;
        String typetrn;
        System.out.println(partyDTO.getXtype());
        if(partyDTO.getXtype().equals("Supplier")){
            type="SUP-";
            typetrn="Supplier Code";
        }else{
            type="CUS-";
            typetrn="Customer Code";
        }


        String generatedKey=service.generateTransactionNumber("party","xcus",type,6);

        // Create Party object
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

        repository.save(party);
        return ResponseEntity.ok(generatedKey);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateParty(@RequestBody PartyDTO partyDTO) {
        try {
            String xcus = partyDTO.getXcus();

            if (xcus == null || xcus.isEmpty()) {
                throw new IllegalArgumentException("Party Code is required for update.");
            }

            // Fetch the existing party
            Party existsParty = repository.findByZidAndXcus(partyDTO.getZid(), xcus);
            if (existsParty == null) {
                throw new IllegalArgumentException("Party not found.");
            }

            // Check if the new xorg is already in use by another party
            boolean isXorgUsed = repository.existsByXorgAndZidAndXcusNot(partyDTO.getXorg(), partyDTO.getZid(), xcus);
            if (isXorgUsed) {
                throw new IllegalArgumentException("The provided organization name is already in use by another party.");
            }

            // Update party fields
            existsParty.setXorg(partyDTO.getXorg());
            existsParty.setXmadd(partyDTO.getXmadd());
            existsParty.setXphone(partyDTO.getXphone());
            existsParty.setXtype(partyDTO.getXtype());
            existsParty.setXgtype(partyDTO.getXgtype());
            existsParty.setXemail(partyDTO.getXemail());
            existsParty.setXcontact(partyDTO.getXcontact());
            existsParty.setXcontactmobile(partyDTO.getXcontactmobile());

            repository.save(existsParty);

            return ResponseEntity.ok(xcus); // Return the updated party code on success
        } catch (IllegalArgumentException ex) {
            // Return a structured error response for client errors
            ApiError apiError = new ApiError(ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
        } catch (Exception ex) {
            // Return a structured error response for server errors
            ex.printStackTrace();
            ApiError apiError = new ApiError("An error occurred while updating Party.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
        }
    }

    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody PartyDTO partyDTO) {
        String xcus = partyDTO.getXcus();

        if (xcus == null || xcus.isEmpty()) {
            return createParty(partyDTO);
        } else {
            return updateParty(partyDTO);
        }
    }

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



        return service.getAllFilteredCus(zid,finalXtype,finalXcus,page, size, sortBy, ascending);
    }


    @Override
    protected CommonService<Party, PartyId> getService() {
        return service;
    }
}
