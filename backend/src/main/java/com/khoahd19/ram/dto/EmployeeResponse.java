package com.khoahd19.ram.dto;

import com.khoahd19.ram.entity.Employee;

public record EmployeeResponse(
        Long employeeId,
        String employeeCode,
        String fullName,
        String email,
        String role,
        String department
) {
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getEmployeeId(), e.getEmployeeCode(), e.getFullName(),
                e.getEmail(), e.getRole(), e.getDepartment());
    }
}
