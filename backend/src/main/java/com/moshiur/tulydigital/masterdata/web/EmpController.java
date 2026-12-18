package com.moshiur.tulydigital.masterdata.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.shared.web.ApiResponse;
import com.moshiur.tulydigital.shared.web.BaseController;
import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.masterdata.domain.EmpId;
import com.moshiur.tulydigital.masterdata.service.EmpService;
import com.moshiur.tulydigital.masterdata.domain.Employee;
import com.moshiur.tulydigital.masterdata.dto.EmployeeDTO;
import com.moshiur.tulydigital.masterdata.repository.EmployeeRepository;
import com.moshiur.tulydigital.masterdata.dto.EmployeeResponseDto;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/employee")
public class EmpController extends BaseController<Employee, EmpId> {

    private static final Logger log = LoggerFactory.getLogger(EmpController.class);


    private final EmployeeRepository repository;


    private final EmpService service;


    private final ChangeLogService changeLogService;

    public EmpController(EmployeeRepository repository, EmpService service, ChangeLogService changeLogService) {
        this.repository = repository;
        this.service = service;
        this.changeLogService = changeLogService;
    }


    @GetMapping("/{zid}/{staff}")
    public ResponseEntity<EmployeeResponseDto> getOneEmployee(
            @PathVariable int zid,
            @PathVariable String staff
    ) {
        EmpId empId = new EmpId(zid, staff);
        return repository.findById(empId)
                .map(employee -> {
                    // Adjust the following line if your Employee entity has a different method or field name for the image.
                    String imageUrl = employee.getXfile() != null
                            ? "/api/images/" + Paths.get(employee.getXfile()).getFileName().toString()
                            : null;
                    return ResponseEntity.ok(new EmployeeResponseDto(employee, imageUrl));
                })
                .orElse(ResponseEntity.notFound().build());
    }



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



    @PatchMapping("/update-profile")
    public ResponseEntity<?> updateProfile(
            @RequestParam("zid") int zid,
            @RequestParam("staff") String staff,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestParam Map<String, String> profileData) {

        try {
            // Update the user profile
            Employee updatedUser = service.updateEmp(zid,staff, profileData, profileImage);

            return ResponseEntity.ok().body(Map.of(
                    "message", "Profile updated successfully",
                    "user", updatedUser
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Failed to process profile image",
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Failed to update profile",
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Updates an existing Employee.
     *
     * @param employeeDTO The request containing updated Employee details.
     * @return ResponseEntity with the Employee ID or an error message.
     */
    @PutMapping("/update")
    public ResponseEntity<?> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        String xstaff = employeeDTO.getXstaff();
        try {
            // Check if the mobile number or NID is already used by another Employee
            boolean isMobileUsed = repository.existsByZidAndXmobileAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXmobile(), employeeDTO.getXstaff());
            boolean isNidUsed = repository.existsByZidAndXnidAndNotThisStaff(employeeDTO.getZid(), employeeDTO.getXnid(), employeeDTO.getXstaff());

            // Validate the request
            if (xstaff == null || xstaff.isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(xstaff,"Employee ID is required for update."));
            } else if (repository.findByZidAndXstaff(employeeDTO.getZid(), xstaff) == null) {
                return ResponseEntity.badRequest().body(new ApiResponse(xstaff,"Employee not found."));
            } else if (isNidUsed) {
                return ResponseEntity.badRequest().body(new ApiResponse(xstaff,"The provided NID is already in use by another Employee."));
            } else if (isMobileUsed) {
                return ResponseEntity.badRequest().body(new ApiResponse(xstaff,"The provided Mobile Number is already in use by another Employee."));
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
            repository.save(existsEmployee);
            return ResponseEntity.ok(xstaff);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            log.error("Failed to save employee {}", xstaff, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(xstaff,"An error occurred while updating Employee."));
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