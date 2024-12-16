package com.moshiur.tulydigital.service;


import com.moshiur.tulydigital.dto.PogrndetailXitemdto;
import com.moshiur.tulydigital.id.PogrndetailId;
import com.moshiur.tulydigital.model.Pogrndetail;
import com.moshiur.tulydigital.repository.PogrndetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class PogrndetailService {

    @Autowired
    private PogrndetailRepository repository;






    public Pogrndetail saveDetail(Pogrndetail detail) {
        return repository.save(detail);
    }


    public Pogrndetail save(Pogrndetail detail) {

        Integer maxXrow = repository.findMaxXrowByZidAndXgrnnumber(detail.getZid(), detail.getXgrnnum());
        if (maxXrow == null) {
            maxXrow = 0;
        }
        detail.setXrow(maxXrow + 1);
        return repository.save(detail);
    }

    public void deleteDetail(PogrndetailId id) {
        repository.deleteById(id);
    }


    public Page<PogrndetailXitemdto> getPogrndetailXitems(int zid,String xgrnnum, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAllByZid(zid,xgrnnum, pageable);
    }

    public Pogrndetail updateByZidAndXgrnnumAndXrow(Pogrndetail detail) {
        return repository.save(detail);
    }


}

