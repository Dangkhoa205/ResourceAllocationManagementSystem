package com.khoahd19.ram.dto;

public record AvailableResource(
        Long employeeId,
        String employeeCode,
        String fullName,
        String role,
        long totalAllocation,
        long available
) {
    public static AvailableResource from(EmployeeUtilization u) {
        return new AvailableResource(u.employeeId(), u.employeeCode(), u.fullName(),
                u.role(), u.totalAllocation(), u.available());
    }
}
