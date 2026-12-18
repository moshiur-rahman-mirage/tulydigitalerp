package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.storage.FileStorage;
import com.moshiur.tulydigital.masterdata.dto.BusinessRequestDto;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Paths;

import com.moshiur.tulydigital.masterdata.domain.Business;
import com.moshiur.tulydigital.masterdata.repository.BusinessRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusinessService {


    private final BusinessRepository businessRepository;
    private final ChangeLogService changeLogService;
    private final FileStorage fileStorage;

    public BusinessService(BusinessRepository businessRepository, ChangeLogService changeLogService, FileStorage fileStorage) {
        this.businessRepository = businessRepository;
        this.changeLogService = changeLogService;
        this.fileStorage = fileStorage;
    }

    /** The business profile with the URL of its logo, if any. */
    public Optional<BusinessRequestDto> getBusinessProfile(Integer zid) {
        return getBusinessById(zid).map(business -> {
            String imageUrl = business.getXimage() != null
                    ? "/api/images/" + Paths.get(business.getXimage()).getFileName().toString()
                    : null;
            return new BusinessRequestDto(business, imageUrl);
        });
    }

    /** Updates the given (non-null) profile fields and, if supplied, the logo. Empty when the business does not exist. */
    @Transactional
    public Optional<Business> updateBusinessProfile(Integer zid, String xname, String xmadd, String xtin, String xbin,
                                                    String xcontactphone, MultipartFile logo) {
        return getBusinessById(zid).map(existingBusiness -> {
            Business originalBusiness = new Business(existingBusiness);

            if (xname != null) existingBusiness.setXname(xname);
            if (xmadd != null) existingBusiness.setXmadd(xmadd);
            if (xtin != null) existingBusiness.setXtin(xtin);
            if (xbin != null) existingBusiness.setXbin(xbin);
            if (xcontactphone != null) existingBusiness.setXcontactphone(xcontactphone);
            if (logo != null && !logo.isEmpty()) {
                existingBusiness.setXimage(storeLogo(logo));
            }

            changeLogService.logChanges("current_user", "business", zid.toString(), null, originalBusiness, existingBusiness);
            return updateZbusiness(zid, existingBusiness);
        });
    }

    private String storeLogo(MultipartFile logo) {
        try {
            return fileStorage.upload(logo).key();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save image", e);
        }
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

