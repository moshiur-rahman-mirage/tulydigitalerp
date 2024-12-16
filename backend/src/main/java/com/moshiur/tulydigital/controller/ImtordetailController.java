package com.moshiur.tulydigital.controller;



import com.moshiur.tulydigital.dto.ImtordetailDto;
import com.moshiur.tulydigital.id.ImtordetailId;
import com.moshiur.tulydigital.model.Imtordetail;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.ImtordetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/imtordetail")
public class ImtordetailController extends BaseController<Imtordetail,ImtordetailId> {

    @Autowired
    private ImtordetailService service;

    @PostMapping
    public ResponseEntity<Imtordetail> save(@RequestBody Imtordetail detail) {
        System.out.println(detail.getZid());
        System.out.println(detail.getXtornum());
        Imtordetail savedDetail = service.save(detail);
        System.out.println(savedDetail);
        return ResponseEntity.ok(savedDetail);
    }

    @GetMapping("/{zid}/{xtornum}")
    public Page<ImtordetailDto> getImtordetail(
            @PathVariable("zid") int zid,
            @PathVariable("xtornum") String xtornum,
            @RequestParam("page") int page,
            @RequestParam("size") int size) {

        return service.getImtordetail(zid,xtornum, page, size);
    }

    @Override
    protected CommonService<Imtordetail, ImtordetailId> getService() {
        return service;
    }
}

