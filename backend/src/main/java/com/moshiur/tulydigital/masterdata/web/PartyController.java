package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.domain.PartyId;
import com.moshiur.tulydigital.masterdata.dto.PartyDTO;
import com.moshiur.tulydigital.masterdata.service.MasterDataSearchService;
import com.moshiur.tulydigital.masterdata.service.PartyService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.BaseController;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("api/parties")
@RestController
public class PartyController extends BaseController<Party, PartyId> {

    private final PartyService service;
    private final MasterDataSearchService searchService;

    public PartyController(PartyService service, MasterDataSearchService searchService) {
        this.service = service;
        this.searchService = searchService;
    }

    @Override
    protected CommonService<Party, PartyId> getService() {
        return service;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createParty(@RequestBody PartyDTO partyDTO) {
        return ResponseEntity.ok(service.createParty(partyDTO));
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateParty(@RequestBody PartyDTO partyDTO) {
        return ResponseEntity.ok(service.updateParty(partyDTO));
    }

    /** Creates the party when no party code is given, otherwise updates it. Returns the party code. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody PartyDTO partyDTO) {
        String xcus = partyDTO.getXcus();
        return xcus == null || xcus.isEmpty() ? createParty(partyDTO) : updateParty(partyDTO);
    }

    @GetMapping("/filteredCus/{xtype}")
    public Page<PartyDTO> getFilteredItem(
            @PathVariable Optional<String> xtype,
            @RequestParam Optional<String> xcus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xcus") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {
        return service.getAllFilteredCus(CurrentUser.zid(), xtype.orElse(""), xcus.orElse(""), page, size, sortBy, ascending);
    }

    @GetMapping("/search/{type}")
    public ResponseEntity<List<Party>> searchItems(@PathVariable("type") String type, @RequestParam("query") String query) {
        return ResponseEntity.ok(searchService.searchParties(CurrentUser.zid(), type, query));
    }
}
