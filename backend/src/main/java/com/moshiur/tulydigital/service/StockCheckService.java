package com.moshiur.tulydigital.service;


import com.moshiur.tulydigital.repository.StockCheckRepository;
import com.moshiur.tulydigital.dto.StockCheckDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockCheckService {

    private final StockCheckRepository repository;

    public StockCheckService(StockCheckRepository repository) {
        this.repository = repository;
    }

    public List<StockCheckDto> getFilteredStock(Long zid, String xwh,String xitem, String xgitem) {
        return repository.findFilteredStock(zid, xwh,xitem, xgitem);
    }
}

