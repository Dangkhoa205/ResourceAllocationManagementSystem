package com.khoahd19.ram.dto;

import com.khoahd19.ram.entity.Allocation;

import java.time.LocalDate;

public record AllocationResponse(
        Long allocationId,
        Long employeeId,
        String employeeCode,
        String employeeName,
        Long projectId,
        String projectCode,
        String projectName,
        Integer allocationPercent,
        String roleInProject,
        LocalDate startDate,
        LocalDate endDate
) {
    public static AllocationResponse from(Allocation a) {
        return new AllocationResponse(
                a.getAllocationId(),
                a.getEmployee().getEmployeeId(),
                a.getEmployee().getEmployeeCode(),
                a.getEmployee().getFullName(),
                a.getProject().getProjectId(),
                a.getProject().getProjectCode(),
                a.getProject().getProjectName(),
                a.getAllocationPercent(),
                a.getRoleInProject(),
                a.getStartDate(),
                a.getEndDate()
        );
    }
}
