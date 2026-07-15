package com.khoahd19.ram.controller;

import com.khoahd19.ram.dto.AvailableResource;
import com.khoahd19.ram.dto.EmployeeUtilization;
import com.khoahd19.ram.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reports")
@Tag(name = "Reporting")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/utilization")
    @Operation(summary = "Employee utilization report (total allocation per employee)")
    public List<EmployeeUtilization> utilization() {
        return reportService.utilization();
    }

    @GetMapping("/available")
    @Operation(summary = "Available resource report (allocation < 100%)")
    public List<AvailableResource> available() {
        return reportService.availableResources();
    }

    @GetMapping("/overloaded")
    @Operation(summary = "Overloaded employee report (allocation > 90%)")
    public List<EmployeeUtilization> overloaded() {
        return reportService.overloadedEmployees();
    }
}
