package com.insurance.claims_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "policy")
@Getter @Setter
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;

    @NotBlank(message = "Policy number is required")
    @Size(max = 30)
    @Column(nullable = false, unique = true, length = 30)
    private String policyNumber;

    @NotNull(message = "Customer is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Product is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProduct product;

    @NotNull(message = "Start date is required")
    @Column(nullable = false)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Column(nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Premium amount is required")
    @DecimalMin(value = "0.01", message = "Premium must be greater than 0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal premiumAmount;

    @NotNull(message = "Sum insured is required")
    @DecimalMin(value = "0.01", message = "Sum insured must be greater than 0")
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal sumInsured;

    @NotBlank(message = "Policy status is required")   // ACTIVE, EXPIRED, CANCELLED
    @Column(nullable = false, length = 20)
    private String policyStatus;
}