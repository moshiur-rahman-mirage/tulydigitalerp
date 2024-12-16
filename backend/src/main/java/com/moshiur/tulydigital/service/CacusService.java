package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.id.CacusId;
import com.moshiur.tulydigital.model.Cacus;
import com.moshiur.tulydigital.repository.CacusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CacusService extends CommonServiceImpl<Cacus, CacusId> {

    private final CacusRepository cacusRepository;

    @Autowired
    public CacusService(NamedParameterJdbcTemplate jdbcTemplate, CacusRepository cacusRepository) {
        super(jdbcTemplate);
        this.cacusRepository = cacusRepository;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<Cacus, CacusId> getRepository() {
        return cacusRepository;
    }

    @Override
    protected String getTableName() {
        return "Cacus";
    }

    @Override
    protected RowMapper<Cacus> getRowMapper() {

        return new BeanPropertyRowMapper<>(Cacus.class);
    }

    @Override
    public Cacus save(Cacus entity) {
        return cacusRepository.save(entity);
    }




}
