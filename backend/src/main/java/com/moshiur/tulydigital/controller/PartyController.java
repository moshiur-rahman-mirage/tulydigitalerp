package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.PartyDTO;

import com.moshiur.tulydigital.model.Cacus;
import com.moshiur.tulydigital.repository.CacusRepository;
import com.moshiur.tulydigital.service.CacusService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/parties")
public class PartyController  {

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


        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(partyDTO.getZid(), typetrn, type, 6);

        // Create Party object
        Cacus party = new Cacus();
        party.setZid(partyDTO.getZid());
        party.setXcus(generatedKey);
        party.setXorg(partyDTO.getXorg());
        party.setXmadd(partyDTO.getXmadd());
        party.setXmobile(partyDTO.getXmobile());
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
    public ResponseEntity<String> updateParty(@RequestBody PartyDTO partyDTO) {
        try {
            String xcus = partyDTO.getXcus();

            if (xcus == null || xcus.isEmpty()) {
                throw new IllegalArgumentException("Party Code  is required for update.");
            }

            // Fetch the existing party
            Cacus existsParty = repository.findByZidAndXcus(partyDTO.getZid(), xcus);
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
            existsParty.setXmobile(partyDTO.getXmobile());
            existsParty.setXphone(partyDTO.getXphone());
            existsParty.setXtype(partyDTO.getXtype());
            existsParty.setXgtype(partyDTO.getXgtype());
            existsParty.setXemail(partyDTO.getXemail());
            existsParty.setXcontact(partyDTO.getXcontact());
            existsParty.setXcontactmobile(partyDTO.getXcontactmobile());

            repository.save(existsParty);

            return ResponseEntity.ok(xcus);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating Party.");
        }
    }

    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody PartyDTO partyDTO) {
        String xcus = partyDTO.getXcus();

        if (xcus == null || xcus.isEmpty()) {
            return createParty(partyDTO);
        } else {
            return updateParty(partyDTO);
        }
    }


}
