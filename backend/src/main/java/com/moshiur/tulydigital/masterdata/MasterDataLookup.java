package com.moshiur.tulydigital.masterdata;

import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.domain.Employee;
import com.moshiur.tulydigital.masterdata.domain.Product;
import com.moshiur.tulydigital.masterdata.repository.PartyRepository;
import com.moshiur.tulydigital.masterdata.repository.ProductRepository;
import com.moshiur.tulydigital.masterdata.service.BusinessService;
import com.moshiur.tulydigital.masterdata.service.EmpService;

import org.springframework.stereotype.Service;

/**
 * Public API of the master data module.
 * Other modules read products, customers, employees and businesses through this facade
 * instead of depending on master data repositories or services directly.
 */
@Service
public class MasterDataLookup {

    private final ProductRepository productRepository;
    private final PartyRepository partyRepository;
    private final EmpService empService;
    private final BusinessService businessService;

    public MasterDataLookup(ProductRepository productRepository, PartyRepository partyRepository,
                            EmpService empService, BusinessService businessService) {
        this.productRepository = productRepository;
        this.partyRepository = partyRepository;
        this.empService = empService;
        this.businessService = businessService;
    }

    public boolean productExists(int zid, String xitem) {
        return productRepository.existsByZidAndXitem(zid, xitem);
    }

    public Product findProduct(int zid, String xitem) {
        return productRepository.findByZidAndXitem(zid, xitem);
    }

    public boolean customerExists(int zid, String xcus) {
        return partyRepository.existsByZidAndXcus(zid, xcus);
    }

    public Employee findEmployee(int zid, String xstaff) {
        return empService.findByZidAndXstaff(zid, xstaff);
    }

    public Business findBusiness(int zid) {
        return businessService.findByZid(zid);
    }
}
