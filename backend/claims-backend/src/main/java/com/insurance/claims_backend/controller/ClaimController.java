package com.insurance.claims_backend.controller;

import com.insurance.claims_backend.entity.Claim;
import com.insurance.claims_backend.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @GetMapping
    public List<Claim> getAll(@RequestParam(required = false) String status) {
        return service.getAll(status);
    }

    @GetMapping("/{id}")
    public Claim getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<Claim> create(@Valid @RequestBody Claim claim) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(claim));
    }

    @PutMapping("/{id}")
    public Claim update(@PathVariable Long id, @Valid @RequestBody Claim claim) {
        return service.update(id, claim);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}