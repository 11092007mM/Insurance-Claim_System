package com.insurance.claims_backend.repository;

import com.insurance.claims_backend.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {
    boolean existsByProductCode(String productCode);
    boolean existsByProductCodeAndProductIdNot(String productCode, Long productId);
}