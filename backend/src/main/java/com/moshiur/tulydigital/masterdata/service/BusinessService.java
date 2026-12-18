package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.repository.BusinessRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusinessService {


    private final BusinessRepository businessRepository;

    public BusinessService(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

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
        Business businessToModify=businessRepository.findByZid(id);
        if(businessToModify!=null){
            businessToModify.setXname(updatedBusiness.getXname());
            businessToModify.setXimage(updatedBusiness.getXimage());
            businessToModify.setXbin(updatedBusiness.getXbin());
            businessToModify.setXtin(updatedBusiness.getXtin());
            businessToModify.setXmadd(updatedBusiness.getXmadd());
            return businessRepository.save(businessToModify);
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

