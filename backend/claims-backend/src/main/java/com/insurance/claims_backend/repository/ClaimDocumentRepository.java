package com.insurance.claims_backend.repository;

import com.insurance.claims_backend.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {

    List<ClaimDocument> findByClaimClaimId(Long claimId);

    List<ClaimDocument> findByVerificationStatus(String verificationStatus);

    long countByVerificationStatus(String verificationStatus);
}