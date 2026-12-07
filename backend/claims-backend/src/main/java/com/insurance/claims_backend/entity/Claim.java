package com.insurance.claims_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "claim")
@Getter @Setter
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;

    @NotBlank(message = "Claim number is required")
    @Size(max = 30)
    @Column(nullable = false, unique = true, length = 30)
    private String claimNumber;

    @NotNull(message = "Policy is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @NotNull(message = "Incident date is required")
    @Column(nullable = false)
    private LocalDate incidentDate;

    @NotNull(message = "Claim date is required")
    @Column(nullable = false)
    private LocalDate claimDate;

    @NotNull(message = "Claimed amount is required")
    @DecimalMin(value = "0.01", message = "Claimed amount must be greater than 0")
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal claimedAmount;

    @Column(precision = 14, scale = 2)
    private BigDecimal approvedAmount;

    @NotBlank(message = "Claim status is required")   // SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, SETTLED
    @Column(nullable = false, length = 20)
    private String claimStatus;

    @Size(max = 255)
    private String remarks;
}