package com.insurance.claims_backend.service;

import com.insurance.claims_backend.entity.Customer;
import com.insurance.claims_backend.exception.DuplicateResourceException;
import com.insurance.claims_backend.exception.ResourceNotFoundException;
import com.insurance.claims_backend.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public List<Customer> getAll(String search) {
        if (search != null && !search.isBlank()) {
            return repo.findByFullNameContainingIgnoreCase(search);
        }
        return repo.findAll();
    }

    public Customer getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    @Transactional
    public Customer create(Customer c) {
        if (repo.existsByCustomerCode(c.getCustomerCode())) {
            throw new DuplicateResourceException("Customer code already exists: " + c.getCustomerCode());
        }
        c.setCustomerId(null);   // make sure it is saved as a new row
        return repo.save(c);
    }

    @Transactional
    public Customer update(Long id, Customer updated) {
        Customer existing = getById(id);
        if (repo.existsByCustomerCodeAndCustomerIdNot(updated.getCustomerCode(), id)) {
            throw new DuplicateResourceException("Customer code already exists: " + updated.getCustomerCode());
        }
        existing.setCustomerCode(updated.getCustomerCode());
        existing.setFullName(updated.getFullName());
        existing.setDateOfBirth(updated.getDateOfBirth());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setAddress(updated.getAddress());
        return repo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Customer existing = getById(id);
        repo.delete(existing);
        repo.flush();   // forces the DB check now, so a foreign key problem becomes a clean 409
    }
}