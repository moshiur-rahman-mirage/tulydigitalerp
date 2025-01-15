package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.id.SalesHeaderId;
import com.moshiur.tulydigital.model.SalesHeader;
import com.moshiur.tulydigital.repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class SalesService extends CommonServiceImpl<SalesHeader, SalesHeaderId> {
    @Autowired
    private SalesRepository headerRepository;
    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<SalesHeader, SalesHeaderId> getRepository() {
        return headerRepository;
    }

    @Override
    protected String getTableName() {
        return "salesheader";
    }

    @Override
    protected RowMapper<SalesHeader> getRowMapper() {
        return new BeanPropertyRowMapper<>(SalesHeader.class);
    }
}
