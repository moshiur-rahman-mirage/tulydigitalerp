package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.EmployeeDTO;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employee")
public class EmpController extends BaseController<Employee, EmpId>{

    @Autowired
    private final PrimaryKeyService primaryKeyService;

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private EmpService service;

    public EmpController(PrimaryKeyService primaryKeyService) {

        this.primaryKeyService = primaryKeyService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createEmp(@RequestBody EmployeeDTO employeeDTO) {

        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(employeeDTO.getZid(), "Employee ID", "EID-", 6);
        System.out.println(employeeDTO.getZid());
        System.out.println("Generated Key "+generatedKey);
        // Create Party object
        Employee employee = new Employee();
        employee.setZid(employeeDTO.getZid());
        employee.setXstaff(generatedKey);
        employee.setXname(employeeDTO.getXname());
        employee.setXmobile(employeeDTO.getXmobile());
        employee.setXmadd(employeeDTO.getXmadd());
        employee.setXhomephone(employeeDTO.getXhomephone());
        employee.setXpadd(employeeDTO.getXpadd());
        employee.setXdeptname(employeeDTO.getXdeptname());
        employee.setXdesignation(employeeDTO.getXdesignation());
        employee.setXbirthdate(employeeDTO.getXbirthdate());
        employee.set_active(employeeDTO.is_active());
        employee.setXnid(employeeDTO.getXnid());

        repository.save(employee);
        return ResponseEntity.ok(generatedKey);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        try {
            String xstaff = employeeDTO.getXstaff();

            if (xstaff == null || xstaff.isEmpty()) {
                throw new IllegalArgumentException("Employee ID  is required for update.");
            }

            // Fetch the existing party
            Employee existsEmployee = repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff);
            if (existsEmployee == null) {
                throw new IllegalArgumentException("Employee not found.");
            }

            // Check if the new xorg is already in use by another party
            boolean isXmobileUsed = repository.existsByZidAndXnid(employeeDTO.getZid(), employeeDTO.getXnid());
            if (isXmobileUsed) {
                throw new IllegalArgumentException("The provided NID is already in use by another Employee.");
            }

            // Update party fields
            existsEmployee.setXname(employeeDTO.getXname());
            existsEmployee.setXmobile(employeeDTO.getXmobile());
            existsEmployee.setXmadd(employeeDTO.getXmadd());
            existsEmployee.setXhomephone(employeeDTO.getXhomephone());
            existsEmployee.setXpadd(employeeDTO.getXpadd());
            existsEmployee.setXdeptname(employeeDTO.getXdeptname());
            existsEmployee.setXdesignation(employeeDTO.getXdesignation());
            existsEmployee.setXbirthdate(employeeDTO.getXbirthdate());
            existsEmployee.set_active(employeeDTO.is_active());
            existsEmployee.setXnid(employeeDTO.getXnid());

            repository.save(existsEmployee);

            return ResponseEntity.ok(xstaff);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating Employee.");
        }
    }

    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody EmployeeDTO employeeDTO) {
        String xstaff = employeeDTO.getXstaff();

        if (xstaff == null || xstaff.isEmpty()) {
            return createEmp(employeeDTO);
        } else {
            return updateEmployee(employeeDTO);
        }
    }

    @Override
    protected CommonService<Employee, EmpId> getService() {
        return service;
    }
}
