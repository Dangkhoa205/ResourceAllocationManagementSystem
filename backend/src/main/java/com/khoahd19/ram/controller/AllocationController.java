package com.khoahd19.ram.controller;

import com.khoahd19.ram.dto.AllocationRequest;
import com.khoahd19.ram.dto.AllocationResponse;
import com.khoahd19.ram.service.AllocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/allocations")
@Tag(name = "Resource Allocation")
public class AllocationController {

    private final AllocationService allocationService;

    public AllocationController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @PostMapping
    @Operation(summary = "Allocate an employee to a project (rejects if total exceeds 100%)")
    public ResponseEntity<AllocationResponse> create(@Valid @RequestBody AllocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(allocationService.create(request));
    }

    @GetMapping
    @Operation(summary = "Get all allocations")
    public List<AllocationResponse> findAll() {
        return allocationService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get allocation by id")
    public AllocationResponse findById(@PathVariable Long id) {
        return allocationService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an allocation (rejects if total exceeds 100%)")
    public AllocationResponse update(@PathVariable Long id,
                                     @Valid @RequestBody AllocationRequest request) {
        return allocationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove an allocation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        allocationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
