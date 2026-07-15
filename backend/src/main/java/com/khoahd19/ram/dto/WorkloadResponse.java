package com.khoahd19.ram.dto;

public record WorkloadResponse(
        Long employeeId,
        String employeeName,
        int totalAllocation,
        int available
) {
}
