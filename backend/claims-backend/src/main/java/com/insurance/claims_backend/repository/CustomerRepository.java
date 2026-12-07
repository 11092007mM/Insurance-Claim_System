package com.insurance.claims_backend.repository;

import com.insurance.claims_backend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByCustomerCode(String customerCode);
    boolean existsByCustomerCodeAndCustomerIdNot(String customerCode, Long customerId);
    List<Customer> findByFullNameContainingIgnoreCase(String name);
}