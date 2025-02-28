package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.model.Party;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.repository.PartyRepository;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.repository.EmployeeRepository;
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

