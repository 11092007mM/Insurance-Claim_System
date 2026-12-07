package com.insurance.claims_backend.service;

import com.insurance.claims_backend.dto.DashboardResponse;
import com.insurance.claims_backend.repository.PolicyRepository;
import com.insurance.claims_backend.repository.ClaimRepository;
import com.insurance.claims_backend.repository.ClaimDocumentRepository;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final PolicyRepository policyRepo;
    private final ClaimRepository claimRepo;
    private final ClaimDocumentRepository documentRepo;

    public DashboardService(
            PolicyRepository policyRepo,
            ClaimRepository claimRepo,
            ClaimDocumentRepository documentRepo) {

        this.policyRepo = policyRepo;
        this.claimRepo = claimRepo;
        this.documentRepo = documentRepo;
    }

    public DashboardResponse getDashboard() {

        DashboardResponse response = new DashboardResponse();

        // Total policies
        response.setTotalPolicies(policyRepo.count());

        // Policies by status
        Map<String, Long> policyStatus = new LinkedHashMap<>();

        policyStatus.put("ACTIVE", policyRepo.countByPolicyStatus("ACTIVE"));
        policyStatus.put("EXPIRED", policyRepo.countByPolicyStatus("EXPIRED"));
        policyStatus.put("CANCELLED", policyRepo.countByPolicyStatus("CANCELLED"));

        response.setPoliciesByStatus(policyStatus);

        // Total claims
        response.setTotalClaims(claimRepo.count());

        // Claims by status
        Map<String, Long> claimStatus = new LinkedHashMap<>();

        claimStatus.put("SUBMITTED", claimRepo.countByClaimStatus("SUBMITTED"));
        claimStatus.put("UNDER_REVIEW", claimRepo.countByClaimStatus("UNDER_REVIEW"));
        claimStatus.put("APPROVED", claimRepo.countByClaimStatus("APPROVED"));
        claimStatus.put("REJECTED", claimRepo.countByClaimStatus("REJECTED"));
        claimStatus.put("SETTLED", claimRepo.countByClaimStatus("SETTLED"));

        response.setClaimsByStatus(claimStatus);

        // Pending documents
        response.setPendingDocuments(
                documentRepo.countByVerificationStatus("PENDING"));

        return response;
    }
}