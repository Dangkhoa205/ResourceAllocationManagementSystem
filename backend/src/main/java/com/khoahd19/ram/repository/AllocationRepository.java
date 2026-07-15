package com.khoahd19.ram.repository;

import com.khoahd19.ram.dto.EmployeeUtilization;
import com.khoahd19.ram.entity.Allocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    List<Allocation> findByEmployeeEmployeeId(Long employeeId);

    List<Allocation> findByProjectProjectId(Long projectId);

    @Query("""
            SELECT COALESCE(SUM(a.allocationPercent), 0)
            FROM Allocation a
            WHERE a.employee.employeeId = :employeeId
            """)
    int totalAllocationOfEmployee(@Param("employeeId") Long employeeId);

    @Query("""
            SELECT COALESCE(SUM(a.allocationPercent), 0)
            FROM Allocation a
            WHERE a.employee.employeeId = :employeeId
              AND a.allocationId <> :excludedAllocationId
            """)
    int totalAllocationOfEmployeeExcluding(@Param("employeeId") Long employeeId,
                                           @Param("excludedAllocationId") Long excludedAllocationId);

    @Query("""
            SELECT new com.khoahd19.ram.dto.EmployeeUtilization(
                e.employeeId, e.employeeCode, e.fullName, e.role,
                COALESCE(SUM(a.allocationPercent), 0))
            FROM Employee e
            LEFT JOIN Allocation a ON a.employee = e
            GROUP BY e.employeeId, e.employeeCode, e.fullName, e.role
            ORDER BY e.employeeId
            """)
    List<EmployeeUtilization> employeeUtilization();
}
