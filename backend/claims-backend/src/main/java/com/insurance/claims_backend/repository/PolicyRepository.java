package com.insurance.claims_backend.repository;

import com.insurance.claims_backend.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByPolicyNumberAndPolicyIdNot(
            String policyNumber, Long policyId);

    List<Policy> findByEndDateBetween(
            LocalDate startDate, LocalDate endDate);

    long countByPolicyStatus(String policyStatus);
}