package com.insurance.claims_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DashboardResponse {

    private long totalPolicies;

    private Map<String, Long> policiesByStatus;

    private long totalClaims;

    private Map<String, Long> claimsByStatus;

    private long pendingDocuments;
}