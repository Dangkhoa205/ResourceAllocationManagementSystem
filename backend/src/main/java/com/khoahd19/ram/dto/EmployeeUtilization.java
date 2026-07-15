package com.khoahd19.ram.dto;

/**
 * Aggregated utilization of one employee (result of GROUP BY + SUM query).
 */
public record EmployeeUtilization(
        Long employeeId,
        String employeeCode,
        String fullName,
        String role,
        long totalAllocation
) {
    public long available() {
        return 100 - totalAllocation;
    }
}
