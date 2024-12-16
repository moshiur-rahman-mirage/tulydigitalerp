package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.id.CacusId;
import com.moshiur.tulydigital.model.Cacus;
import com.moshiur.tulydigital.service.CacusService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import com.moshiur.tulydigital.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/cacus")
public class CacusController extends BaseController<Cacus, CacusId> {

    @Autowired
    private CacusService cacusService;

    @Autowired
    private PrimaryKeyService primaryKeyService;

    @Override
    protected CommonService<Cacus, CacusId> getService() {
        return cacusService;
    }

    @PostMapping
    public Cacus createCacus(@RequestBody Cacus cacus) {
        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(cacus.getZid(), "Party Code", "PAR-", 6);
        cacus.setXcus(generatedKey);
        cacus.setZtime(LocalDateTime.now());
        cacus.setZauserid(SecurityContextHolder.getContext().getAuthentication().getName());
        return cacusService.save(cacus);
    }

}
