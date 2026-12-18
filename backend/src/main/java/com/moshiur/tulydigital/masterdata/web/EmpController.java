package com.moshiur.tulydigital.masterdata.web;

import com.moshiur.tulydigital.masterdata.domain.EmpId;
import com.moshiur.tulydigital.masterdata.domain.Employee;
import com.moshiur.tulydigital.masterdata.dto.EmployeeDTO;
import com.moshiur.tulydigital.masterdata.dto.EmployeeResponseDto;
import com.moshiur.tulydigital.masterdata.service.EmpService;
import com.moshiur.tulydigital.shared.service.CommonService;
import com.moshiur.tulydigital.shared.web.BaseController;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/employee")
public class EmpController extends BaseController<Employee, EmpId> {

    private final EmpService service;

    public EmpController(EmpService service) {
        this.service = service;
    }

    @Override
    protected CommonService<Employee, EmpId> getService() {
        return service;
    }

    @GetMapping("/{zid}/{staff}")
    public ResponseEntity<EmployeeResponseDto> getOneEmployee(@PathVariable int zid, @PathVariable String staff) {
        return service.getEmployee(zid, staff)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    public ResponseEntity<String> createEmp(@RequestBody EmployeeDTO employeeDTO) {
        return ResponseEntity.ok(service.createEmployee(employeeDTO));
    }

    @PatchMapping("/update-profile")
    public ResponseEntity<?> updateProfile(
            @RequestParam("zid") int zid,
            @RequestParam("staff") String staff,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestParam Map<String, String> profileData) {
        try {
            Employee updatedUser = service.updateEmp(zid, staff, profileData, profileImage);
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

    @PutMapping("/update")
    public ResponseEntity<String> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        return ResponseEntity.ok(service.updateEmployee(employeeDTO));
    }

    /** Creates the employee when no staff ID is given, otherwise updates it. Returns the staff ID. */
    @PostMapping("/createOrUpdate")
    public ResponseEntity<String> createOrUpdate(@RequestBody EmployeeDTO employeeDTO) {
        String xstaff = employeeDTO.getXstaff();
        return xstaff == null || xstaff.isEmpty() ? createEmp(employeeDTO) : updateEmployee(employeeDTO);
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
        return service.getFilteredEmp(zid, xstaff.orElse(""), xdeptname.orElse(""), xdesignation.orElse(""),
                page, size, sortBy, ascending);
    }
}
