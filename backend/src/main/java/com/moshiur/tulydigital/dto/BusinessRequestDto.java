package com.moshiur.tulydigital.dto;

import com.moshiur.tulydigital.model.Business;
import com.moshiur.tulydigital.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

@Data
    public class BusinessRequestDto  {
    private Integer zid;
        private String name;
        private String ximage;
        private String xmadd;
        private String xtin;
        private String xbin;
        private String xcontactphone;
        private String xname;
        private String imageUrl;

    public BusinessRequestDto(Business business, String imageUrl) {
        this.zid = business.getZid();
        this.xname = business.getXname();
        this.xmadd = business.getXmadd();
        this.xtin = business.getXtin();
        this.xcontactphone=business.getXcontactphone();
        this.xbin = business.getXbin();
        this.ximage = business.getXimage();
        this.imageUrl = imageUrl;
    }




    }
