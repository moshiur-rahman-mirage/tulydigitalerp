package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmpService extends CommonServiceImpl<Employee, EmpId> {

    private final EmployeeRepository repository;
    private final PrimaryKeyService primaryKeyService;

    public EmpService(EmployeeRepository repository, PrimaryKeyService primaryKeyService) {
        this.repository = repository;
        this.primaryKeyService = primaryKeyService;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public EmployeeRepository getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "Employee";
    }

    @Override
    protected RowMapper<Employee> getRowMapper() {
        return new BeanPropertyRowMapper<>(Employee.class);
    }

    public Employee createPdmst(Employee pdmst) {
        if (existsByZidAndXmobile(pdmst.getZid(), pdmst.getXmobile())) {
            throw new IllegalArgumentException("Validation failed: A Employee with the same mobile number already exists.");
        }
        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(pdmst.getZid(), "Staff ID", "EID-", 4);
        pdmst.setXstaff("1" + generatedKey.substring(Math.max(0, generatedKey.length() - 4)));
        pdmst.setZtime(LocalDateTime.now());
        pdmst.setZauserid(SecurityContextHolder.getContext().getAuthentication().getName());

        return save(pdmst);
    }



    public boolean existsByZidAndXmobile(Integer zid, String xmobile) {
        return repository.existsByZidAndXmobile(zid, xmobile);
    }





    public Employee findByZidAndXstaff(int zid, String xstaff) {
        return repository.findByZidAndXstaff(zid, xstaff);
    }
}
