package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.masterdata.repository.EmployeeRepository;
import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.repository.PartyRepository;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ValidationServiceImpl implements ValidationService {

    private final PartyRepository partyRepository;  // Assumed to be injected
    private final ProductRepository caitem;
    private final EmployeeRepository pdmst;
    private final JdbcTemplate jdbcTemplate;



    @Autowired
    public ValidationServiceImpl(PartyRepository customerRepository, ProductRepository productRepository, EmployeeRepository pdmst, JdbcTemplate jdbcTemplate) {
        this.partyRepository = customerRepository;
        this.caitem = productRepository;
        this.pdmst = pdmst;
        this.jdbcTemplate = jdbcTemplate;
    }



    @Override
    public boolean isValidParty(int zid, String xcus) {
        Party cusPresent = partyRepository.findByZidAndXcus(zid,xcus);
        if (cusPresent==null){
            return false;
        }else{
            return true;
        }
    }

    @Override
    public boolean isValidProductId(int zid,String xitem) {
        Product itemPresent=caitem.findByZidAndXitem(zid,xitem);
        if(itemPresent==null){
            return false;
        }else{
            return true;
        }
    }

    @Override
    public boolean isValidEmp(int zid,String xstaff){
        return pdmst.existsByZidAndXstaff(zid,xstaff);
    }

    @Override
    public boolean isValidNumber(String numberText) {
        try {
            Integer.parseInt(numberText);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean isDetailPresent(String tableName, String transactionColumn, String transactionNumber) {
        String query = String.format("SELECT COUNT(*) FROM %s WHERE %s = ?", tableName, transactionColumn);
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, transactionNumber);
        return count != null && count > 0;
    }

}

