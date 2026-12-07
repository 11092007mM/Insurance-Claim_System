package com.insurance.claims_backend.service;

import com.insurance.claims_backend.entity.Claim;
import com.insurance.claims_backend.entity.ClaimDocument;
import com.insurance.claims_backend.exception.BusinessRuleException;
import com.insurance.claims_backend.exception.ResourceNotFoundException;
import com.insurance.claims_backend.repository.ClaimDocumentRepository;
import com.insurance.claims_backend.repository.ClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ClaimDocumentService {

    private static final Set<String> STATUSES = Set.of("PENDING", "VERIFIED", "REJECTED");

    private final ClaimDocumentRepository docRepo;
    private final ClaimRepository claimRepo;

    public ClaimDocumentService(ClaimDocumentRepository docRepo, ClaimRepository claimRepo) {
        this.docRepo = docRepo;
        this.claimRepo = claimRepo;
    }

    public List<ClaimDocument> getAll(Long claimId) {
        if (claimId != null) {
            return docRepo.findByClaimClaimId(claimId);
        }
        return docRepo.findAll();
    }

    public List<ClaimDocument> getPending() {
        return docRepo.findByVerificationStatus("PENDING");
    }

    public ClaimDocument getById(Long id) {
        return docRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim document not found with id " + id));
    }

    @Transactional
    public ClaimDocument create(ClaimDocument doc) {
        Claim claim = loadClaim(doc);
        normaliseStatus(doc);
        doc.setDocumentId(null);
        doc.setClaim(claim);
        return docRepo.save(doc);
    }

    @Transactional
    public ClaimDocument update(Long id, ClaimDocument updated) {
        ClaimDocument existing = getById(id);
        Claim claim = loadClaim(updated);
        normaliseStatus(updated);

        existing.setClaim(claim);
        existing.setDocumentType(updated.getDocumentType());
        existing.setDocumentReference(updated.getDocumentReference());
        existing.setReceivedDate(updated.getReceivedDate());
        existing.setVerificationStatus(updated.getVerificationStatus());
        existing.setRemarks(updated.getRemarks());
        return docRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        docRepo.delete(getById(id));
    }

    private Claim loadClaim(ClaimDocument doc) {
        if (doc.getClaim() == null || doc.getClaim().getClaimId() == null) {
            throw new BusinessRuleException("Claim id is required to add a document");
        }
        return claimRepo.findById(doc.getClaim().getClaimId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Claim not found with id " + doc.getClaim().getClaimId()));
    }

    private void normaliseStatus(ClaimDocument doc) {
        String s = doc.getVerificationStatus().trim().toUpperCase();
        if (!STATUSES.contains(s)) {
            throw new BusinessRuleException("Invalid verification status. Allowed: " + STATUSES);
        }
        doc.setVerificationStatus(s);
    }
}