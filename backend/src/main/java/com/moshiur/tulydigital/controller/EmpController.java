package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.EmployeeDTO;
import com.moshiur.tulydigital.dto.PartyDTO;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.EmpService;
import com.moshiur.tulydigital.service.PrimaryKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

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

//        String generatedKey = primaryKeyService.getGeneratedPrimaryKey(employeeDTO.getZid(), "Employee ID", "EID-", 3);
//        generatedKey="1"+generatedKey.substring(4,7);
        String generatedKey=service.generateTransactionNumber("employee","xstaff","1",3);
        System.out.println(generatedKey);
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
        employee.setIs_active(employeeDTO.getIs_active());
        employee.setXnid(employeeDTO.getXnid());

        repository.save(employee);
        return ResponseEntity.ok(generatedKey);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        try {
            String xstaff = employeeDTO.getXstaff();
            boolean isMobileUsed = repository.existsByZidAndXmobileAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXmobile(),employeeDTO.getXstaff());
            Employee existsEmployee = repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff);
            boolean isNidUsed = repository.existsByZidAndXnidAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXnid(),employeeDTO.getXstaff());

            if (xstaff == null || xstaff.isEmpty()) {
                throw new IllegalArgumentException("Employee ID  is required for update.");
            }else if (existsEmployee == null) {
                throw new IllegalArgumentException("Employee not found.");
            }else if (isNidUsed) {
                throw new IllegalArgumentException("The provided NID is already in use by another Employee.");
            }else if (isMobileUsed) {
                throw new IllegalArgumentException("The provided Mobile Number is already in use by another Employee.");
            }

            existsEmployee.setXname(employeeDTO.getXname());
            existsEmployee.setXmobile(employeeDTO.getXmobile());
            existsEmployee.setXmadd(employeeDTO.getXmadd());
            existsEmployee.setXhomephone(employeeDTO.getXhomephone());
            existsEmployee.setXpadd(employeeDTO.getXpadd());
            existsEmployee.setXdeptname(employeeDTO.getXdeptname());
            existsEmployee.setXdesignation(employeeDTO.getXdesignation());
            existsEmployee.setXbirthdate(employeeDTO.getXbirthdate());
            existsEmployee.setIs_active(employeeDTO.getIs_active());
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


    @GetMapping("/filteredEmployee/{zid}")
    public Page<EmployeeDTO> getFilteredItem(
            @PathVariable int zid,
            @RequestParam Optional<String> xdeptname,
            @RequestParam Optional<String> xdesignation,
            @RequestParam Optional<String> xstaff,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xstaff") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

            String finalStaff = xstaff.orElse("");
            String finalDept = xdeptname.orElse("");
            String finalDesig = xdesignation.orElse("");



        return service.getFilteredEmp(zid,finalStaff,finalDept,finalDesig,page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<Employee, EmpId> getService() {
        return service;
    }
}
