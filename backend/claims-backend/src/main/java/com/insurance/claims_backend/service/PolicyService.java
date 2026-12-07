package com.insurance.claims_backend.service;

import com.insurance.claims_backend.entity.Policy;
import com.insurance.claims_backend.entity.Customer;
import com.insurance.claims_backend.entity.InsuranceProduct;

import com.insurance.claims_backend.repository.PolicyRepository;
import com.insurance.claims_backend.repository.CustomerRepository;
import com.insurance.claims_backend.repository.InsuranceProductRepository;
import com.insurance.claims_backend.repository.ClaimRepository;

import com.insurance.claims_backend.exception.ResourceNotFoundException;
import com.insurance.claims_backend.exception.DuplicateResourceException;
import com.insurance.claims_backend.exception.BusinessRuleException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PolicyService {

    private final PolicyRepository policyRepo;
    private final CustomerRepository customerRepo;
    private final InsuranceProductRepository productRepo;
    private final ClaimRepository claimRepo;

    public PolicyService(
            PolicyRepository policyRepo,
            CustomerRepository customerRepo,
            InsuranceProductRepository productRepo,
            ClaimRepository claimRepo) {

        this.policyRepo = policyRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.claimRepo = claimRepo;
    }

    // Get all policies
    public List<Policy> getAll() {
        return policyRepo.findAll();
    }

    // Get policy by ID
    public Policy getById(Long id) {
        return policyRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Policy not found with id " + id));
    }

    // Create a new policy
    @Transactional
    public Policy create(Policy policy) {

        if (policyRepo.existsByPolicyNumber(
                policy.getPolicyNumber())) {

            throw new DuplicateResourceException(
                    "Policy number already exists: "
                            + policy.getPolicyNumber());
        }

        if (!policy.getEndDate().isAfter(policy.getStartDate())) {
            throw new BusinessRuleException(
                    "End date must be after start date");
        }

        Customer customer = customerRepo.findById(
                        policy.getCustomer().getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));

        InsuranceProduct product = productRepo.findById(
                        policy.getProduct().getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Insurance product not found"));

        // Prevent using inactive products
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BusinessRuleException(
                    "Cannot create a policy using an inactive insurance product");
        }

        policy.setPolicyId(null);
        policy.setCustomer(customer);
        policy.setProduct(product);

        return policyRepo.save(policy);
    }

    // Update an existing policy
    @Transactional
    public Policy update(Long id, Policy updated) {

        Policy existing = getById(id);

        if (policyRepo.existsByPolicyNumberAndPolicyIdNot(
                updated.getPolicyNumber(), id)) {

            throw new DuplicateResourceException(
                    "Policy number already exists");
        }

        if (!updated.getEndDate().isAfter(updated.getStartDate())) {
            throw new BusinessRuleException(
                    "End date must be after start date");
        }

        Customer customer = customerRepo.findById(
                        updated.getCustomer().getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));

        InsuranceProduct product = productRepo.findById(
                        updated.getProduct().getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Insurance product not found"));

        // Prevent assigning an inactive product
        // Allow existing policies to retain their inactive product
        if (!product.getProductId().equals(
                existing.getProduct().getProductId())
                && !Boolean.TRUE.equals(product.getActive())) {

            throw new BusinessRuleException(
                    "Cannot assign an inactive insurance product to a policy");
        }

        existing.setPolicyNumber(updated.getPolicyNumber());
        existing.setCustomer(customer);
        existing.setProduct(product);
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setPremiumAmount(updated.getPremiumAmount());
        existing.setSumInsured(updated.getSumInsured());
        existing.setPolicyStatus(updated.getPolicyStatus());

        return policyRepo.save(existing);
    }

    // Delete a policy only if no claims are associated with it
    @Transactional
    public void delete(Long id) {

        Policy existing = getById(id);

        if (claimRepo.existsByPolicyPolicyId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete policy because claims are associated with it");
        }

        policyRepo.delete(existing);
        policyRepo.flush();
    }

    // Get policies expiring within the specified number of days
    public List<Policy> getExpiringPolicies(int days) {

        if (days < 0) {
            throw new BusinessRuleException(
                    "Days cannot be negative");
        }

        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);

        return policyRepo.findByEndDateBetween(today, futureDate);
    }
}