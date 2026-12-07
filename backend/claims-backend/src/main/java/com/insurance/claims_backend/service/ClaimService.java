package com.insurance.claims_backend.service;

import com.insurance.claims_backend.entity.Claim;
import com.insurance.claims_backend.entity.Policy;
import com.insurance.claims_backend.exception.BusinessRuleException;
import com.insurance.claims_backend.exception.DuplicateResourceException;
import com.insurance.claims_backend.exception.ResourceNotFoundException;
import com.insurance.claims_backend.repository.ClaimRepository;
import com.insurance.claims_backend.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ClaimService {

    private static final Set<String> STATUSES =
            Set.of("SUBMITTED", "UNDER_REVIEW", "APPROVED", "REJECTED", "SETTLED");

    private final ClaimRepository claimRepo;
    private final PolicyRepository policyRepo;

    public ClaimService(ClaimRepository claimRepo, PolicyRepository policyRepo) {
        this.claimRepo = claimRepo;
        this.policyRepo = policyRepo;
    }

    public List<Claim> getAll(String status) {
        if (status != null && !status.isBlank()) {
            return claimRepo.findByClaimStatus(status.trim().toUpperCase());
        }
        return claimRepo.findAll();
    }

    public Claim getById(Long id) {
        return claimRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id " + id));
    }

    @Transactional
    public Claim create(Claim claim) {
        if (claimRepo.existsByClaimNumber(claim.getClaimNumber())) {
            throw new DuplicateResourceException("Claim number already exists: " + claim.getClaimNumber());
        }
        Policy policy = validateAndLoadPolicy(claim);
        claim.setClaimId(null);
        claim.setPolicy(policy);
        return claimRepo.save(claim);
    }

    @Transactional
    public Claim update(Long id, Claim updated) {
        Claim existing = getById(id);
        if (claimRepo.existsByClaimNumberAndClaimIdNot(updated.getClaimNumber(), id)) {
            throw new DuplicateResourceException("Claim number already exists: " + updated.getClaimNumber());
        }
        Policy policy = validateAndLoadPolicy(updated);

        existing.setClaimNumber(updated.getClaimNumber());
        existing.setPolicy(policy);
        existing.setIncidentDate(updated.getIncidentDate());
        existing.setClaimDate(updated.getClaimDate());
        existing.setClaimedAmount(updated.getClaimedAmount());
        existing.setApprovedAmount(updated.getApprovedAmount());
        existing.setClaimStatus(updated.getClaimStatus());
        existing.setRemarks(updated.getRemarks());
        return claimRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Claim existing = getById(id);
        claimRepo.delete(existing);
        claimRepo.flush();   // a claim that still has documents gives a clean 409
    }

    // All business rules for a claim live here
    private Policy validateAndLoadPolicy(Claim c) {
        if (c.getPolicy() == null || c.getPolicy().getPolicyId() == null) {
            throw new BusinessRuleException("Policy id is required to register a claim");
        }
        Policy policy = policyRepo.findById(c.getPolicy().getPolicyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy not found with id " + c.getPolicy().getPolicyId()));

        if (c.getIncidentDate().isAfter(c.getClaimDate())) {
            throw new BusinessRuleException("Incident date cannot be after claim date");
        }

        // KEY RULE: incident date must be within the policy period
        if (c.getIncidentDate().isBefore(policy.getStartDate())
                || c.getIncidentDate().isAfter(policy.getEndDate())) {
            throw new BusinessRuleException("Incident date " + c.getIncidentDate()
                    + " is outside the policy period (" + policy.getStartDate()
                    + " to " + policy.getEndDate() + ")");
        }

        if (c.getClaimedAmount().compareTo(policy.getSumInsured()) > 0) {
            throw new BusinessRuleException("Claimed amount cannot exceed the sum insured of "
                    + policy.getSumInsured());
        }

        if (c.getApprovedAmount() != null
                && c.getApprovedAmount().compareTo(c.getClaimedAmount()) > 0) {
            throw new BusinessRuleException("Approved amount cannot exceed the claimed amount");
        }

        String status = c.getClaimStatus().trim().toUpperCase();
        if (!STATUSES.contains(status)) {
            throw new BusinessRuleException("Invalid claim status. Allowed: " + STATUSES);
        }
        c.setClaimStatus(status);
        return policy;
    }
}