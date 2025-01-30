package com.moshiur.tulydigital.service;
import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.repository.BusinessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusinessService {

    @Autowired
    private BusinessRepository businessRepository;

    public List<Business> getAllZbusinesses() {
        return businessRepository.findAll();
    }

    public Optional<Business> getBusinessById(Integer id) {
        return businessRepository.findById(id);
    }

    public Business createZbusiness(Business business) {
        return businessRepository.save(business);
    }

    public Business updateZbusiness(Integer id, Business updatedBusiness) {
        if (businessRepository.existsById(id)) {
            updatedBusiness.setZid(id);
            return businessRepository.save(updatedBusiness);
        }
        return null;
    }

    public void deleteZbusiness(Integer id) {
        businessRepository.deleteById(id);
    }

    public Business findByZid(int zid){

        return businessRepository.findByZid(zid);
    }
}

