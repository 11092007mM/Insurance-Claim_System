package com.insurance.claims_backend.controller;

import com.insurance.claims_backend.entity.Policy;
import com.insurance.claims_backend.service.PolicyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    // Get all policies
    @GetMapping
    public List<Policy> getAll() {
        return service.getAll();
    }

    // Get policy by ID
    @GetMapping("/{id}")
    public Policy getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Create a new policy
    @PostMapping
    public ResponseEntity<Policy> create(
            @Valid @RequestBody Policy policy) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(policy));
    }

    // Update an existing policy
    @PutMapping("/{id}")
    public Policy update(
            @PathVariable Long id,
            @Valid @RequestBody Policy policy) {

        return service.update(id, policy);
    }

    // Delete a policy
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Get policies expiring within the specified number of days
    @GetMapping("/expiring")
    public List<Policy> getExpiringPolicies(
            @RequestParam(defaultValue = "30") int days) {

        return service.getExpiringPolicies(days);
    }
}
