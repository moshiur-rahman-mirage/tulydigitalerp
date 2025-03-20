package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.repository.XcodesRepository;
import com.moshiur.tulydigital.model.Codes;
import com.moshiur.tulydigital.id.XcodesId;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class XcodesService {

    private final XcodesRepository repository;

    public XcodesService(XcodesRepository repository) {
        this.repository = repository;
    }

    public Codes save(Codes codes) {
        return repository.save(codes);
    }

    public boolean existsByZidAndXtypeAndXcode(Integer zid, String xtype,String xcode) {
        return repository.existsByZidAndXtypeAndXcode(zid, xtype,xcode);
    }

    @Cacheable(value = "codes", key = "#p0")
    public List<Codes> findByXtype(String xtype){
        System.out.println(" xtype=" + xtype);
        return repository.findByXtype(xtype);
    }


    public Optional<Codes> findById(XcodesId id) {
        return repository.findById(id);
    }

    public void deleteById(XcodesId id) {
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

