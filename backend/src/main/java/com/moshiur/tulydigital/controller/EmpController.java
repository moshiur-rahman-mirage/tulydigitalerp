package com.moshiur.tulydigital.controller;

import com.moshiur.tulydigital.dto.EmployeeDTO;
import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.ApiError;
import com.moshiur.tulydigital.model.Employee;
import com.moshiur.tulydigital.repository.EmployeeRepository;
import com.moshiur.tulydigital.service.ChangeLogService;
import com.moshiur.tulydigital.service.CommonService;
import com.moshiur.tulydigital.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/employee")
public class EmpController extends BaseController<Employee, EmpId> {

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private EmpService service;

    @Autowired
    private ChangeLogService changeLogService;

    /**
     * Creates a new Employee.
     *
     * @param employeeDTO The request containing Employee details.
     * @return ResponseEntity with the generated Employee ID or an error message.
     */
    @PostMapping("/create")
    public ResponseEntity<String> createEmp(@RequestBody EmployeeDTO employeeDTO) {
        // Generate a unique Employee ID
        String generatedKey = service.generateTransactionNumber("employee", "xstaff", "1", 3);
        System.out.println(generatedKey);

        // Create an Employee object from the DTO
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

        // Save the Employee to the database
        repository.save(employee);

        // Log the creation of the Employee
        changeLogService.logChanges(
                "current_user", // Replace with actual user ID
                "employee",
                generatedKey,
                null, // No row for header
                null, // Old data is null for POST
                employee // New data
        );

        // Return the generated Employee ID
        return ResponseEntity.ok(generatedKey);
    }

    /**
     * Updates an existing Employee.
     *
     * @param employeeDTO The request containing updated Employee details.
     * @return ResponseEntity with the Employee ID or an error message.
     */
    @PostMapping("/update")
    public ResponseEntity<?> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        try {
            String xstaff = employeeDTO.getXstaff();

            // Check if the mobile number or NID is already used by another Employee
            boolean isMobileUsed = repository.existsByZidAndXmobileAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXmobile(), employeeDTO.getXstaff());
            boolean isNidUsed = repository.existsByZidAndXnidAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXnid(), employeeDTO.getXstaff());

            // Validate the request
            if (xstaff == null || xstaff.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiError("Employee ID is required for update."));
            } else if (repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff) == null) {
                return ResponseEntity.badRequest().body(new ApiError("Employee not found."));
            } else if (isNidUsed) {
                return ResponseEntity.badRequest().body(new ApiError("The provided NID is already in use by another Employee."));
            } else if (isMobileUsed) {
                return ResponseEntity.badRequest().body(new ApiError("The provided Mobile Number is already in use by another Employee."));
            }

            // Retrieve the existing Employee
            Employee existsEmployee = repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff);

            // Log the old data before updating
            changeLogService.logChanges(
                    "current_user", // Replace with actual user ID
                    "employee",
                    xstaff,
                    null, // No row for header
                    existsEmployee, // Old data
                    employeeDTO // New data
            );

            // Update the Employee fields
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

            // Save the updated Employee to the database
            repository.save(existsEmployee);

            // Return the Employee ID
            return ResponseEntity.ok(xstaff);
        } catch (IllegalArgumentException ex) {
            // Handle invalid arguments
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            // Handle unexpected errors
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError("An error occurred while updating Employee."));
        }
    }

    /**
     * Creates or updates an Employee based on the presence of an Employee ID.
     *
     * @param employeeDTO The request containing Employee details.
     * @return ResponseEntity with the Employee ID or an error message.
     */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> createOrUpdate(@RequestBody EmployeeDTO employeeDTO) {
        String xstaff = employeeDTO.getXstaff();

        // If Employee ID is not provided, create a new Employee
        if (xstaff == null || xstaff.isEmpty()) {
            return createEmp(employeeDTO);
        } else {
            // Otherwise, update the existing Employee
            return updateEmployee(employeeDTO);
        }
    }

    /**
     * Retrieves a paginated list of filtered Employees.
     *
     * @param zid          The zone ID.
     * @param xdeptname    Optional department name filter.
     * @param xdesignation Optional designation filter.
     * @param xstaff       Optional Employee ID filter.
     * @param page         The page number (default: 0).
     * @param size         The page size (default: 10).
     * @param sortBy       The field to sort by (default: "xstaff").
     * @param ascending    Whether to sort in ascending order (default: true).
     * @return A paginated list of filtered Employees.
     */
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

        // Use the provided filters or default to empty strings
        String finalStaff = xstaff.orElse("");
        String finalDept = xdeptname.orElse("");
        String finalDesig = xdesignation.orElse("");

        // Retrieve the filtered Employees from the service
        return service.getFilteredEmp(zid, finalStaff, finalDept, finalDesig, page, size, sortBy, ascending);
    }

    @Override
    protected CommonService<Employee, EmpId> getService() {
        return service;
    }
}