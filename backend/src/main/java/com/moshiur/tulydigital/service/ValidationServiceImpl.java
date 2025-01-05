package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.model.Party;
import com.moshiur.tulydigital.model.Product;
import com.moshiur.tulydigital.repository.CacusRepository;
import com.moshiur.tulydigital.repository.ProductRepository;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ValidationServiceImpl implements ValidationService {

    private final CacusRepository cacusRepository;  // Assumed to be injected
    private final ProductRepository caitem;
    private final EmployeeRepository pdmst;
    private final JdbcTemplate jdbcTemplate;



    @Autowired
    public ValidationServiceImpl(CacusRepository customerRepository, ProductRepository productRepository, EmployeeRepository pdmst, JdbcTemplate jdbcTemplate) {
        this.cacusRepository = customerRepository;
        this.caitem = productRepository;
        this.pdmst = pdmst;
        this.jdbcTemplate = jdbcTemplate;
    }



    @Override
    public boolean isValidParty(int zid, String xcus) {
        Party cusPresent = cacusRepository.findByZidAndXcus(zid,xcus);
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

