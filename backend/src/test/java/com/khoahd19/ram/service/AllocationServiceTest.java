package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.AllocationRequest;
import com.khoahd19.ram.dto.AllocationResponse;
import com.khoahd19.ram.entity.Allocation;
import com.khoahd19.ram.entity.Employee;
import com.khoahd19.ram.entity.Project;
import com.khoahd19.ram.entity.ProjectStatus;
import com.khoahd19.ram.exception.AllocationExceededException;
import com.khoahd19.ram.exception.EmployeeNotFoundException;
import com.khoahd19.ram.exception.ProjectNotAllocatableException;
import com.khoahd19.ram.exception.ProjectNotFoundException;
import com.khoahd19.ram.repository.AllocationRepository;
import com.khoahd19.ram.repository.EmployeeRepository;
import com.khoahd19.ram.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AllocationServiceTest {

    @Mock
    private AllocationRepository allocationRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private AllocationService allocationService;

    private Employee employee;
    private Project activeProject;
    private Project completedProject;

    @BeforeEach
    void setUp() {
        employee = new Employee("EMP001", "Tuan Ho Anh", "tuanha@company.com",
                "Senior Developer", "FSOFT-Q1");
        employee.setEmployeeId(1L);

        activeProject = new Project("NCG", "NCG Project", "Customer A",
                null, null, ProjectStatus.ACTIVE);
        activeProject.setProjectId(2L);

        completedProject = new Project("OLD", "Finished Project", "Customer B",
                null, null, ProjectStatus.COMPLETED);
        completedProject.setProjectId(3L);
    }

    private AllocationRequest request(Long projectId, int percent) {
        return new AllocationRequest(1L, projectId, percent, "Backend Developer", null, null);
    }

    @Test
    @DisplayName("Create allocation successfully when total <= 100%")
    void createAllocationSuccess() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(activeProject));
        when(allocationRepository.totalAllocationOfEmployee(1L)).thenReturn(40);
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(inv -> {
            Allocation a = inv.getArgument(0);
            a.setAllocationId(10L);
            return a;
        });

        AllocationResponse response = allocationService.create(request(2L, 60));

        assertThat(response.allocationPercent()).isEqualTo(60);
        assertThat(response.employeeCode()).isEqualTo("EMP001");
        verify(allocationRepository).save(any(Allocation.class));
    }

    @Test
    @DisplayName("Business Rule 2: reject when total allocation exceeds 100%")
    void rejectWhenTotalAllocationExceeds100() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(activeProject));
        when(allocationRepository.totalAllocationOfEmployee(1L)).thenReturn(60);

        assertThatThrownBy(() -> allocationService.create(request(2L, 50)))
                .isInstanceOf(AllocationExceededException.class)
                .hasMessage("Employee allocation exceeds 100%");
        verify(allocationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Total allocation of exactly 100% is accepted")
    void acceptExactly100Percent() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(activeProject));
        when(allocationRepository.totalAllocationOfEmployee(1L)).thenReturn(60);
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(inv -> inv.getArgument(0));

        AllocationResponse response = allocationService.create(request(2L, 40));

        assertThat(response.allocationPercent()).isEqualTo(40);
    }

    @Test
    @DisplayName("Business Rule 3: reject allocation to a COMPLETED project")
    void rejectCompletedProject() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(3L)).thenReturn(Optional.of(completedProject));

        assertThatThrownBy(() -> allocationService.create(request(3L, 30)))
                .isInstanceOf(ProjectNotAllocatableException.class);
        verify(allocationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Throw EmployeeNotFoundException for unknown employee")
    void employeeNotFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> allocationService.create(request(2L, 30)))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("Throw ProjectNotFoundException for unknown project")
    void projectNotFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> allocationService.create(request(99L, 30)))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    @DisplayName("Update excludes the allocation itself from the 100% check")
    void updateExcludesSelfFromTotal() {
        Allocation existing = new Allocation(employee, activeProject, 50,
                "Backend Developer", null, null);
        existing.setAllocationId(10L);

        when(allocationRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(activeProject));
        when(allocationRepository.totalAllocationOfEmployeeExcluding(1L, 10L)).thenReturn(30);
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(inv -> inv.getArgument(0));

        AllocationResponse response = allocationService.update(10L, request(2L, 70));

        assertThat(response.allocationPercent()).isEqualTo(70);
    }

    @Test
    @DisplayName("Update rejects when other allocations plus new percent exceed 100%")
    void updateRejectsWhenExceeds() {
        Allocation existing = new Allocation(employee, activeProject, 50,
                "Backend Developer", null, null);
        existing.setAllocationId(10L);

        when(allocationRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(activeProject));
        when(allocationRepository.totalAllocationOfEmployeeExcluding(1L, 10L)).thenReturn(60);

        assertThatThrownBy(() -> allocationService.update(10L, request(2L, 50)))
                .isInstanceOf(AllocationExceededException.class);
    }
}
