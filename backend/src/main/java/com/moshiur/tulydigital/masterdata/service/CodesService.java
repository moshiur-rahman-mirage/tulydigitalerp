package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

import com.moshiur.tulydigital.masterdata.domain.Codes;
import com.moshiur.tulydigital.masterdata.domain.CodesId;
import com.moshiur.tulydigital.masterdata.repository.CodesRepository;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CodesService {

    private final CodesRepository repository;
    private final ChangeLogService changeLogService;

    public CodesService(CodesRepository repository, ChangeLogService changeLogService) {
        this.repository = repository;
        this.changeLogService = changeLogService;
    }

    /** Adds a reference code; the code must be unique within its type and not blank. */
    @Transactional
    @CacheEvict(value = "codes", allEntries = true)
    public Codes createCode(Codes codes) {
        if (existsByZidAndXtypeAndXcode(codes.getZid(), codes.getXtype(), codes.getXcode())) {
            throw new BusinessRuleException("Validation failed: A code with the same type already exists.");
        }
        if ("".equals(codes.getXcode())) {
            throw new BusinessRuleException("Validation failed: Blank name is not accepted.");
        }
        Codes savedCodes = repository.save(codes);
        changeLogService.logChanges("current_user", "codes", codes.getXtype(), codes.getXcode(), null, codes);
        return savedCodes;
    }

    /** Replaces a code's attributes; its key (zid, type, code) cannot change. Empty when the code does not exist. */
    @Transactional
    public Optional<Codes> updateCode(Integer zid, String xtype, String xcode, Codes updatedCodes) {
        return repository.findById(new CodesId(zid, xtype, xcode)).map(existing -> {
            updatedCodes.setZid(zid);
            updatedCodes.setXtype(xtype);
            updatedCodes.setXcode(xcode);
            changeLogService.logChanges("current_user", "xcodes", updatedCodes.getXtype(), updatedCodes.getXcode(), null, updatedCodes);
            return repository.save(updatedCodes);
        });
    }

    /** Deletes a code; false when it does not exist. */
    @Transactional
    @CacheEvict(value = "codes", allEntries = true)
    public boolean deleteCode(Codes codes) {
        CodesId id = new CodesId(codes.getZid(), codes.getXtype(), codes.getXcode());
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    public Codes save(Codes codes) {
        return repository.save(codes);
    }

    public boolean existsByZidAndXtypeAndXcode(Integer zid, String xtype,String xcode) {
        return repository.existsByZidAndXtypeAndXcode(zid, xtype,xcode);
    }

    /** The business's codes of one type (cached per business and type). */
    @Cacheable(value = "codes", key = "#zid + ':' + #xtype")
    public List<Codes> findByXtype(int zid, String xtype) {
        return repository.findByZidAndXtype(zid, xtype);
    }


    public Optional<Codes> findById(CodesId id) {
        return repository.findById(id);
    }

    public void deleteById(CodesId id) {
        repository.deleteById(id);
    }


    public List<Codes> findXcodes(Integer zid, String xtype, String xcode) {
        Specification<Codes> spec = Specification.where(zidEquals(zid))
                .and(xtypeEquals(xtype))
                .and(xcodeEquals(xcode));
        return repository.findAll(spec);
    }

    private Specification<Codes> zidEquals(Integer zid) {
        return (root, query, builder) -> builder.equal(root.get("zid"), zid);
    }

    private Specification<Codes> xtypeEquals(String xtype) {
        return (root, query, builder) ->
                xtype == null || xtype.isEmpty() ? builder.conjunction() : builder.equal(root.get("xtype"), xtype);
    }


    public List<Codes> searchByText(int zid, String xtype, String searchText) {
        return repository.findBySearchTextAndZid(zid, xtype, searchText);
    }

    public List<Codes> findActiveXcodesByZidAndXtype(int zid, String xtype) {
        return repository.findActiveXcodesByZidAndType(zid, xtype);
    }


    private Specification<Codes> xcodeEquals(String xcode) {
        return (root, query, builder) ->
                xcode == null || xcode.isEmpty() ? builder.conjunction() : builder.equal(root.get("xcode"), xcode);
    }
}

