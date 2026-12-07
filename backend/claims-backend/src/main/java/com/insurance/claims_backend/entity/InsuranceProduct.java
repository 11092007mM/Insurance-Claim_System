package com.insurance.claims_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "insurance_product")
@Getter @Setter
public class InsuranceProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @NotBlank(message = "Product code is required")
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String productCode;

    @NotBlank(message = "Product name is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String productName;

    @NotBlank(message = "Insurance type is required")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String insuranceType;

    @Size(max = 255)
    private String description;

    @NotNull(message = "Base premium is required")
    @DecimalMin(value = "0.01", message = "Base premium must be greater than 0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePremium;

    @Column(nullable = false)
    private Boolean active = true;
}