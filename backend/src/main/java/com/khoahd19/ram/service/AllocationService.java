package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.AllocationRequest;
import com.khoahd19.ram.dto.AllocationResponse;
import com.khoahd19.ram.entity.Allocation;
import com.khoahd19.ram.entity.Employee;
import com.khoahd19.ram.entity.Project;
import com.khoahd19.ram.entity.ProjectStatus;
import com.khoahd19.ram.exception.AllocationExceededException;
import com.khoahd19.ram.exception.AllocationNotFoundException;
import com.khoahd19.ram.exception.EmployeeNotFoundException;
import com.khoahd19.ram.exception.ProjectNotAllocatableException;
import com.khoahd19.ram.exception.ProjectNotFoundException;
import com.khoahd19.ram.repository.AllocationRepository;
import com.khoahd19.ram.repository.EmployeeRepository;
import com.khoahd19.ram.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AllocationService {

    private static final Logger log = LoggerFactory.getLogger(AllocationService.class);
    private static final int MAX_TOTAL_ALLOCATION = 100;

    private final AllocationRepository allocationRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;

    public AllocationService(AllocationRepository allocationRepository,
                             EmployeeRepository employeeRepository,
                             ProjectRepository projectRepository) {
        this.allocationRepository = allocationRepository;
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
    }

    /**
     * Business Rule 1: 0 < allocation <= 100 (also enforced by Bean Validation).
     * Business Rule 2: total allocation of one employee must not exceed 100%.
     * Business Rule 3: cannot allocate to a COMPLETED project.
     */
    public AllocationResponse create(AllocationRequest request) {
        Employee employee = getEmployee(request.employeeId());
        Project project = getProject(request.projectId());

        validatePercentRange(request.allocationPercent());
        validateProjectAllocatable(project);

        int currentTotal = allocationRepository.totalAllocationOfEmployee(employee.getEmployeeId());
        validateTotalAllocation(currentTotal, request.allocationPercent());

        Allocation allocation = new Allocation(employee, project, request.allocationPercent(),
                request.roleInProject(), request.startDate(), request.endDate());
        Allocation saved = allocationRepository.save(allocation);

        log.info("Created allocation id={} employee={} project={} percent={}%",
                saved.getAllocationId(), employee.getEmployeeCode(),
                project.getProjectCode(), saved.getAllocationPercent());
        return AllocationResponse.from(saved);
    }

    public AllocationResponse update(Long allocationId, AllocationRequest request) {
        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new AllocationNotFoundException(allocationId));

        Employee employee = getEmployee(request.employeeId());
        Project project = getProject(request.projectId());

        validatePercentRange(request.allocationPercent());
        validateProjectAllocatable(project);

        // Exclude this allocation itself when checking the 100% rule
        int totalOfOthers = allocationRepository.totalAllocationOfEmployeeExcluding(
                employee.getEmployeeId(), allocationId);
        validateTotalAllocation(totalOfOthers, request.allocationPercent());

        allocation.setEmployee(employee);
        allocation.setProject(project);
        allocation.setAllocationPercent(request.allocationPercent());
        allocation.setRoleInProject(request.roleInProject());
        allocation.setStartDate(request.startDate());
        allocation.setEndDate(request.endDate());
        Allocation saved = allocationRepository.save(allocation);

        log.info("Updated allocation id={} employee={} project={} percent={}%",
                saved.getAllocationId(), employee.getEmployeeCode(),
                project.getProjectCode(), saved.getAllocationPercent());
        return AllocationResponse.from(saved);
    }

    public void delete(Long allocationId) {
        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new AllocationNotFoundException(allocationId));
        allocationRepository.delete(allocation);
        log.info("Removed allocation id={} employee={} project={}",
                allocationId, allocation.getEmployee().getEmployeeCode(),
                allocation.getProject().getProjectCode());
    }

    @Transactional(readOnly = true)
    public List<AllocationResponse> findAll() {
        return allocationRepository.findAll().stream().map(AllocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AllocationResponse findById(Long id) {
        return allocationRepository.findById(id)
                .map(AllocationResponse::from)
                .orElseThrow(() -> new AllocationNotFoundException(id));
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private void validatePercentRange(int percent) {
        if (percent <= 0 || percent > MAX_TOTAL_ALLOCATION) {
            throw new AllocationExceededException(
                    "Allocation percent must be between 1 and 100");
        }
    }

    private void validateProjectAllocatable(Project project) {
        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new ProjectNotAllocatableException(project.getProjectCode());
        }
    }

    private void validateTotalAllocation(int existingTotal, int newPercent) {
        if (existingTotal + newPercent > MAX_TOTAL_ALLOCATION) {
            throw new AllocationExceededException();
        }
    }
}
