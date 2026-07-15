package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.EmployeeRequest;
import com.khoahd19.ram.dto.EmployeeResponse;
import com.khoahd19.ram.dto.WorkloadResponse;
import com.khoahd19.ram.entity.Employee;
import com.khoahd19.ram.exception.DuplicateCodeException;
import com.khoahd19.ram.exception.EmployeeNotFoundException;
import com.khoahd19.ram.repository.AllocationRepository;
import com.khoahd19.ram.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AllocationRepository allocationRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           AllocationRepository allocationRepository) {
        this.employeeRepository = employeeRepository;
        this.allocationRepository = allocationRepository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmployeeCode(request.employeeCode())) {
            throw new DuplicateCodeException("Employee code already exists: " + request.employeeCode());
        }
        Employee employee = new Employee(request.employeeCode(), request.fullName(),
                request.email(), request.role(), request.department());
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(EmployeeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(getEmployee(id));
    }

    @Transactional(readOnly = true)
    public WorkloadResponse getWorkload(Long id) {
        Employee employee = getEmployee(id);
        int total = allocationRepository.totalAllocationOfEmployee(id);
        return new WorkloadResponse(employee.getEmployeeId(), employee.getFullName(),
                total, 100 - total);
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
