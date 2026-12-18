package com.moshiur.tulydigital.shared.config;

import org.springframework.stereotype.Component;

@Component
public class ApplicationContextData {
    private Integer zid;

    public Integer getZid() {
        return zid;
    }

    public void setZid(Integer zid) {
        this.zid = zid;
    }
}
