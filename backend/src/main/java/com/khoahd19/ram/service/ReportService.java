package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.AvailableResource;
import com.khoahd19.ram.dto.EmployeeUtilization;
import com.khoahd19.ram.repository.AllocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final int OVERLOAD_THRESHOLD = 90;
    private static final int FULL_ALLOCATION = 100;

    private final AllocationRepository allocationRepository;

    public ReportService(AllocationRepository allocationRepository) {
        this.allocationRepository = allocationRepository;
    }

    /** 4.1 Employee Utilization Report: total allocation per employee. */
    public List<EmployeeUtilization> utilization() {
        return allocationRepository.employeeUtilization();
    }

    /** 4.2 Available Resource Report: employees with total allocation < 100%. */
    public List<AvailableResource> availableResources() {
        return allocationRepository.employeeUtilization().stream()
                .filter(u -> u.totalAllocation() < FULL_ALLOCATION)
                .map(AvailableResource::from)
                .toList();
    }

    /** 4.3 Overloaded Employee Report: employees with total allocation > 90%. */
    public List<EmployeeUtilization> overloadedEmployees() {
        return allocationRepository.employeeUtilization().stream()
                .filter(u -> u.totalAllocation() > OVERLOAD_THRESHOLD)
                .toList();
    }
}
