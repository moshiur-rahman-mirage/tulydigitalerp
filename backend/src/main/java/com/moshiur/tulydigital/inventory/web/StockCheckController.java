package com.moshiur.tulydigital.inventory.web;

import com.moshiur.tulydigital.shared.security.CurrentUser;

import com.moshiur.tulydigital.inventory.dto.StockCheckDto;
import com.moshiur.tulydigital.inventory.service.StockCheckService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockCheckController {

    private final StockCheckService service;

    public StockCheckController(StockCheckService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<StockCheckDto>> getStocks(
            @RequestParam String xwh,
            @RequestParam String xitem,
            @RequestParam String xgitem
    ) {

        return ResponseEntity.ok(service.getFilteredStock((long) CurrentUser.zid(), xwh,xitem, xgitem));
    }
}

