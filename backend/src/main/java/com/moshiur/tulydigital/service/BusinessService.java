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


//    public Business updateZbusines33s(Integer id, Business updatedBusiness) {
//        return businessRepository.findById(id)
//                .map(existingBusiness -> {
//                    // Update fields
//                    existingBusiness.setName(updatedBusiness.getName());
//                    existingBusiness.setXimage(updatedBusiness.getXimage());
//                    // Save the updated entity
//                    return businessRepository.save(existingBusiness);
//                })
//                .orElseThrow(() -> new RuntimeException("Business not found"));
//    }

    public void deleteZbusiness(Integer id) {
        businessRepository.deleteById(id);
    }

    public Business findByZid(int zid){

        return businessRepository.findByZid(zid);
    }
}

