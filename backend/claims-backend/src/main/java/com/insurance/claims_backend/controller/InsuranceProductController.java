package com.insurance.claims_backend.controller;

import com.insurance.claims_backend.entity.InsuranceProduct;
import com.insurance.claims_backend.service.InsuranceProductService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class InsuranceProductController {

    private final InsuranceProductService service;

    public InsuranceProductController(InsuranceProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<InsuranceProduct> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public InsuranceProduct getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<InsuranceProduct> create(
            @Valid @RequestBody InsuranceProduct product) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(product));
    }

    @PutMapping("/{id}")
    public InsuranceProduct update(
            @PathVariable Long id,
            @Valid @RequestBody InsuranceProduct product) {

        return service.update(id, product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}