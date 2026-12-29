export const API_URL = 'http://localhost:8080/api';

export interface Customer {
  customerId?: number;
  customerCode: string;
  fullName: string;
  dateOfBirth: string;
  phone?: string;
  email?: string;
  address?: string;
}

export interface InsuranceProduct {
  productId?: number;
  productCode: string;
  productName: string;
  insuranceType: string;
  description?: string;
  basePremium: number;
  active: boolean;
}

export interface Policy {
  policyId?: number;
  policyNumber: string;
  customer: Customer;
  product: InsuranceProduct;
  startDate: string;
  endDate: string;
  premiumAmount: number;
  sumInsured: number;
  policyStatus: string;
}

export interface Claim {
  claimId?: number;
  claimNumber: string;
  policy: Policy;
  incidentDate: string;
  claimDate: string;
  claimedAmount: number;
  approvedAmount?: number | null;
  claimStatus: string;
  remarks?: string;
}

export interface ClaimDocument {
  documentId?: number;
  claim: Claim;
  documentType: string;
  documentReference: string;
  receivedDate?: string | null;
  verificationStatus: string;
  remarks?: string;
}

export interface DashboardResponse {
  totalPolicies: number;
  policiesByStatus: Record<string, number>;
  totalClaims: number;
  claimsByStatus: Record<string, number>;
  pendingDocuments: number;
}

export const POLICY_STATUSES = ['ACTIVE', 'EXPIRED', 'CANCELLED'];
export const CLAIM_STATUSES = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED'];
export const DOC_STATUSES = ['PENDING', 'VERIFIED', 'REJECTED'];

// Turns a backend error into text we can show on screen
export function errorText(err: any): string {
  const body = err?.error;
  if (!body || typeof body === 'string') {
    return err?.status === 0 ? 'Cannot reach the server. Is the backend running?' : 'Unexpected error';
  }
  const fields = body.fieldErrors ? Object.values(body.fieldErrors).join(', ') : '';
  return fields ? `${body.message}: ${fields}` : body.message;
}