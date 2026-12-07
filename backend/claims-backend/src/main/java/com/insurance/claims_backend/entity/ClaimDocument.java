package com.insurance.claims_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "claim_document")
@Getter @Setter
public class ClaimDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long documentId;

    @NotNull(message = "Claim is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @NotBlank(message = "Document type is required")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String documentType;

    @NotBlank(message = "Document reference is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String documentReference;

    private LocalDate receivedDate;

    @NotBlank(message = "Verification status is required")   // PENDING, VERIFIED, REJECTED
    @Column(nullable = false, length = 20)
    private String verificationStatus;

    @Size(max = 255)
    private String remarks;
}