package com.khoahd19.ram.dto;

import com.khoahd19.ram.entity.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectRequest(
        @NotBlank(message = "Project code is required")
        @Size(max = 20, message = "Project code must be at most 20 characters")
        String projectCode,

        @NotBlank(message = "Project name is required")
        @Size(max = 200, message = "Project name must be at most 200 characters")
        String projectName,

        @Size(max = 100, message = "Customer must be at most 100 characters")
        String customer,

        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "Status is required (PLANNING, ACTIVE, COMPLETED)")
        ProjectStatus status
) {
}
