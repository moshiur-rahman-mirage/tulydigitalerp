package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.repository.XcodesRepository;
import com.moshiur.tulydigital.model.Xcodes;
import com.moshiur.tulydigital.id.XcodesId;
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

    public Xcodes save(Xcodes xcodes) {
        return repository.save(xcodes);
    }

    public boolean existsByZidAndXtypeAndXcode(Integer zid, String xtype,String xcode) {
        return repository.existsByZidAndXtypeAndXcode(zid, xtype,xcode);
    }

    public List<Xcodes> findByZidAndXtype(int zid,String xtype){
        return repository.findByZidAndXtype(zid,xtype);
    }


    public Optional<Xcodes> findById(XcodesId id) {
        return repository.findById(id);
    }

    public void deleteById(XcodesId id) {
        repository.deleteById(id);
    }
    public List<Xcodes> findXcodes(Integer zid, String xtype, String xcode) {
        Specification<Xcodes> spec = Specification.where(zidEquals(zid))
                .and(xtypeEquals(xtype))
                .and(xcodeEquals(xcode));
        return repository.findAll(spec);
    }

    private Specification<Xcodes> zidEquals(Integer zid) {
        return (root, query, builder) -> builder.equal(root.get("zid"), zid);
    }

    private Specification<Xcodes> xtypeEquals(String xtype) {
        return (root, query, builder) ->
                xtype == null || xtype.isEmpty() ? builder.conjunction() : builder.equal(root.get("xtype"), xtype);
    }


    public List<Xcodes> searchByText(int zid,String xtype,String searchText) {
        return repository.findBySearchTextAndZid(zid, xtype, searchText);
    }

    public List<Xcodes> findActiveXcodesByZidAndXtype(int zid,String xtype) {
        return repository.findActiveXcodesByZidAndType(zid, xtype);
    }


    private Specification<Xcodes> xcodeEquals(String xcode) {
        return (root, query, builder) ->
                xcode == null || xcode.isEmpty() ? builder.conjunction() : builder.equal(root.get("xcode"), xcode);
    }
}

