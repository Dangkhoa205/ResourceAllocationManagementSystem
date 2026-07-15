package com.khoahd19.ram.dto;

import com.khoahd19.ram.entity.Project;
import com.khoahd19.ram.entity.ProjectStatus;

import java.time.LocalDate;

public record ProjectResponse(
        Long projectId,
        String projectCode,
        String projectName,
        String customer,
        LocalDate startDate,
        LocalDate endDate,
        ProjectStatus status
) {
    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getProjectId(), p.getProjectCode(), p.getProjectName(),
                p.getCustomer(), p.getStartDate(), p.getEndDate(), p.getStatus());
    }
}
