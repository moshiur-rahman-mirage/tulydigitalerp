package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import com.moshiur.tulydigital.masterdata.dto.EmployeeResponseDto;
import org.springframework.transaction.annotation.Transactional;
import java.nio.file.Paths;

import com.moshiur.tulydigital.shared.exception.NotFoundException;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.masterdata.domain.EmpId;
import com.moshiur.tulydigital.masterdata.domain.Employee;
import com.moshiur.tulydigital.masterdata.dto.EmployeeDTO;
import com.moshiur.tulydigital.masterdata.repository.EmployeeRepository;
import com.moshiur.tulydigital.shared.storage.FileStorage;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EmpService extends CommonServiceImpl<Employee, EmpId> {

    private final EmployeeRepository repository;
    private final FileStorage fileStorage;

    @PersistenceContext
    private EntityManager entityManager;

    private final ChangeLogService changeLogService;

    public EmpService(EmployeeRepository repository, FileStorage fileStorage, ChangeLogService changeLogService) {
        this.repository = repository;
        this.fileStorage = fileStorage;
        this.changeLogService = changeLogService;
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


    public boolean existsByZidAndXmobile(Integer zid, String xmobile) {
        return repository.existsByZidAndXmobile(zid, xmobile);
    }



    public Employee updateEmp(int zid,String staff, Map<String, String> profileData, MultipartFile profileImage) throws IOException {
        // Find the user by zid
        EmpId empId = new EmpId(zid, staff);
        Optional<Employee> optionalEmp = repository.findById(empId);
        if (optionalEmp.isEmpty()) {
            throw new NotFoundException("Employee not found");
        }

        Employee employee = optionalEmp.get();

        // Update user fields from profileData
        if (profileData.containsKey("xname")) {
            employee.setXname(profileData.get("xname"));
        }
        if (profileData.containsKey("xdeptname")) {
            employee.setXdeptname(profileData.get("xdeptname"));
        }
        if (profileData.containsKey("xdesignation")) {
            employee.setXdesignation(profileData.get("xdesignation"));
        }
        if (profileData.containsKey("xmobile")) {
            employee.setXmobile(profileData.get("xmobile"));
        }
        if (profileData.containsKey("xhomephone")) {
            employee.setXhomephone(profileData.get("xhomephone"));
        }
        if (profileData.containsKey("xmadd")) {
            employee.setXmadd(profileData.get("xmadd"));
        }
        if (profileData.containsKey("xpadd")) {
            employee.setXpadd(profileData.get("xpadd"));
        }
        if (profileImage != null && !profileImage.isEmpty()) {
            String imagePath = fileStorage.upload(profileImage).key();
            employee.setXfile(imagePath);
        }
        return repository.save(employee);
    }
    public Employee findByZidAndXstaff(int zid, String xstaff) {
        return repository.findByZidAndXstaff(zid, xstaff);
    }

    public Page<EmployeeDTO> getFilteredEmp(
            int zid, String staff, String deptname,String designation,
            int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.masterdata.dto.EmployeeDTO(" +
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


    // ---------------------------------------------------------------- read / create / update

    /** The employee with the URL of their profile image, if any. */
    public Optional<EmployeeResponseDto> getEmployee(int zid, String staff) {
        return repository.findById(new EmpId(zid, staff)).map(employee -> {
            String imageUrl = employee.getXfile() != null
                    ? "/api/images/" + Paths.get(employee.getXfile()).getFileName().toString()
                    : null;
            return new EmployeeResponseDto(employee, imageUrl);
        });
    }

    /** Creates an employee with a generated staff ID; returns the ID. */
    @Transactional
    public String createEmployee(EmployeeDTO employeeDTO) {
        String generatedKey = generateTransactionNumber("employee", "xstaff", "1", 3);
        Employee employee = new Employee();
        employee.setZid(employeeDTO.getZid());
        employee.setXstaff(generatedKey);
        applyDto(employee, employeeDTO);
        repository.save(employee);
        changeLogService.logChanges("current_user", "employee", generatedKey, null, null, employee);
        return generatedKey;
    }

    /** Updates an employee; the NID and mobile number must not belong to another employee. Returns the staff ID. */
    @Transactional
    public String updateEmployee(EmployeeDTO employeeDTO) {
        String xstaff = employeeDTO.getXstaff();
        boolean isMobileUsed = repository.existsByZidAndXmobileAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXmobile(), xstaff);
        boolean isNidUsed = repository.existsByZidAndXnidAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXnid(), xstaff);

        if (xstaff == null || xstaff.isEmpty()) {
            throw new BusinessRuleException("Employee ID is required for update.", xstaff);
        }
        Employee existing = repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff);
        if (existing == null) {
            throw new BusinessRuleException("Employee not found.", xstaff);
        } else if (isNidUsed) {
            throw new BusinessRuleException("The provided NID is already in use by another Employee.", xstaff);
        } else if (isMobileUsed) {
            throw new BusinessRuleException("The provided Mobile Number is already in use by another Employee.", xstaff);
        }

        changeLogService.logChanges("current_user", "employee", xstaff, null, existing, employeeDTO);
        applyDto(existing, employeeDTO);
        repository.save(existing);
        return xstaff;
    }

    private static void applyDto(Employee employee, EmployeeDTO employeeDTO) {
        employee.setXname(employeeDTO.getXname());
        employee.setXmobile(employeeDTO.getXmobile());
        employee.setXmadd(employeeDTO.getXmadd());
        employee.setXhomephone(employeeDTO.getXhomephone());
        employee.setXpadd(employeeDTO.getXpadd());
        employee.setXdeptname(employeeDTO.getXdeptname());
        employee.setXdesignation(employeeDTO.getXdesignation());
        employee.setXbirthdate(employeeDTO.getXbirthdate());
        employee.setIs_active(employeeDTO.getIs_active());
        employee.setXnid(employeeDTO.getXnid());
    }
}
