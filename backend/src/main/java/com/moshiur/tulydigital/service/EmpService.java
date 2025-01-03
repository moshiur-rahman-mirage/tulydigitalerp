package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.EmployeeDTO;
import com.moshiur.tulydigital.dto.PartyDTO;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmpService extends CommonServiceImpl<Employee, EmpId> {

    private final EmployeeRepository repository;
    private final PrimaryKeyService primaryKeyService;

    @PersistenceContext
    private EntityManager entityManager;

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
        return "employee";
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

    public Page<EmployeeDTO> getFilteredEmp(
            int zid, String staff, String deptname,String designation,
            int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.dto.EmployeeDTO(" +
                        "zid, xstaff, xname, xdeptname, xdesignation, xmobile, xhomephone, xmadd, xpadd, xbirthdate, xnid,COALESCE(is_active, false)) " +
                        "FROM Employee WHERE zid = :zid"
        );

        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(1) FROM Employee WHERE zid = :zid"
        );

        // Dynamic conditions
        if (staff != null && !staff.isEmpty()) {
            baseQuery.append(" AND xstaff = :staff");
            countQuery.append(" AND xstaff = :staff");
        }
        if (deptname != null && !deptname.isEmpty()) {
            baseQuery.append(" AND xdeptname = :deptname");
            countQuery.append(" AND xdeptname = :deptname");
        }
        if (designation != null && !designation.isEmpty()) {
            baseQuery.append(" AND xdesignation = :designation");
            countQuery.append(" AND xdesignation = :designation");
        }

        // Sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            baseQuery.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            baseQuery.append(" ORDER BY xstaff ASC"); // Default sorting
        }

        // Count query
        TypedQuery<Long> countTypedQuery = entityManager.createQuery(countQuery.toString(), Long.class);
        countTypedQuery.setParameter("zid", zid);
        if (staff != null && !staff.isEmpty()) countTypedQuery.setParameter("staff", staff);
        if (deptname != null && !deptname.isEmpty()) countTypedQuery.setParameter("deptname", deptname);
        if (designation != null && !designation.isEmpty()) countTypedQuery.setParameter("designation", designation);

        long totalRecords = countTypedQuery.getSingleResult();

        // Data query with pagination
        TypedQuery<EmployeeDTO> dataQuery = entityManager.createQuery(baseQuery.toString(), EmployeeDTO.class);
        dataQuery.setParameter("zid", zid);
        if (staff != null && !staff.isEmpty()) dataQuery.setParameter("staff", staff);
        if (deptname != null && !deptname.isEmpty()) dataQuery.setParameter("deptname", deptname);
        if (designation != null && !designation.isEmpty()) dataQuery.setParameter("designation", designation);

        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<EmployeeDTO> results = dataQuery.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }
}
