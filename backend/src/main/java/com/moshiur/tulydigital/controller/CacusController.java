package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.PartyDTO;
import com.moshiur.tulydigital.id.PartyId;
import com.moshiur.tulydigital.model.Party;
import com.moshiur.tulydigital.service.CacusService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import com.moshiur.tulydigital.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/cacus")
public class CacusController extends BaseController<Party, PartyId> {

    @Autowired
    private CacusService cacusService;

    @Autowired
    private PrimaryKeyService primaryKeyService;

    @Override
    protected CommonService<Party, PartyId> getService() {
        return cacusService;
    }

    @PostMapping
    public Party createCacus(@RequestBody Party party) {
        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(party.getZid(), "Party Code", "PAR-", 6);
        party.setXcus(generatedKey);
        party.setZtime(LocalDateTime.now());
        party.setZauserid(SecurityContextHolder.getContext().getAuthentication().getName());
        return cacusService.save(party);
    }



}
