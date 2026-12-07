package com.insurance.claims_backend.service;

import com.insurance.claims_backend.entity.InsuranceProduct;
import com.insurance.claims_backend.exception.DuplicateResourceException;
import com.insurance.claims_backend.exception.ResourceNotFoundException;
import com.insurance.claims_backend.repository.InsuranceProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InsuranceProductService {

    private final InsuranceProductRepository repo;

    public InsuranceProductService(InsuranceProductRepository repo) {
        this.repo = repo;
    }

    public List<InsuranceProduct> getAll() {
        return repo.findAll();
    }

    public InsuranceProduct getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Insurance product not found with id " + id));
    }

    @Transactional
    public InsuranceProduct create(InsuranceProduct product) {

        if (repo.existsByProductCode(product.getProductCode())) {
            throw new DuplicateResourceException(
                    "Product code already exists: " + product.getProductCode());
        }

        product.setProductId(null);

        return repo.save(product);
    }

    @Transactional
    public InsuranceProduct update(Long id, InsuranceProduct updated) {

        InsuranceProduct existing = getById(id);

        if (repo.existsByProductCodeAndProductIdNot(
                updated.getProductCode(), id)) {

            throw new DuplicateResourceException(
                    "Product code already exists: " + updated.getProductCode());
        }

        existing.setProductCode(updated.getProductCode());
        existing.setProductName(updated.getProductName());
        existing.setInsuranceType(updated.getInsuranceType());
        existing.setDescription(updated.getDescription());
        existing.setBasePremium(updated.getBasePremium());
        existing.setActive(updated.getActive());

        return repo.save(existing);
    }

    @Transactional
    public void delete(Long id) {

        InsuranceProduct existing = getById(id);

        existing.setActive(false);

        repo.save(existing);
    }
}