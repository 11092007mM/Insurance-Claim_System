package com.insurance.claims_backend.controller;

import com.insurance.claims_backend.entity.ClaimDocument;
import com.insurance.claims_backend.service.ClaimDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claim-documents")
public class ClaimDocumentController {

    private final ClaimDocumentService service;

    public ClaimDocumentController(ClaimDocumentService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClaimDocument> getAll(@RequestParam(required = false) Long claimId) {
        return service.getAll(claimId);
    }

    @GetMapping("/pending")
    public List<ClaimDocument> getPending() {
        return service.getPending();
    }

    @GetMapping("/{id}")
    public ClaimDocument getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<ClaimDocument> create(@Valid @RequestBody ClaimDocument doc) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(doc));
    }

    @PutMapping("/{id}")
    public ClaimDocument update(@PathVariable Long id, @Valid @RequestBody ClaimDocument doc) {
        return service.update(id, doc);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}