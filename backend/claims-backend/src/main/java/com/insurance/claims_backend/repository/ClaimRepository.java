package com.insurance.claims_backend.repository;

import com.insurance.claims_backend.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    boolean existsByClaimNumber(String claimNumber);
    boolean existsByClaimNumberAndClaimIdNot(String claimNumber, Long claimId);
    boolean existsByPolicyPolicyId(Long policyId);          // used to block deleting policies that have claims
    List<Claim> findByClaimStatus(String claimStatus);
    List<Claim> findByPolicyPolicyId(Long policyId);
    long countByClaimStatus(String claimStatus);
}