package com.moshiur.tulydigital.masterdata.dto;

import com.moshiur.tulydigital.masterdata.domain.Employee;

public class EmployeeResponseDto {
    private Employee employee;
    private String imageUrl;

    public EmployeeResponseDto(Employee employee, String imageUrl) {
        this.employee = employee;
        this.imageUrl = imageUrl;
    }

    // Getters and setters

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
