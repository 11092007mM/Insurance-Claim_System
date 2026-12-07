USE insurance_db;

-- ---------------------------------------------------------------------
-- Customers (6)
-- ---------------------------------------------------------------------
INSERT INTO customer (customer_code, full_name, date_of_birth, phone, email, address) VALUES
('CUST-001', 'Aarav Sharma',   '1988-04-12', '9876543210', 'aarav.sharma@example.com',  '12 MG Road, Bengaluru, Karnataka'),
('CUST-002', 'Priya Nair',     '1992-09-23', '9845012345', 'priya.nair@example.com',    '45 Marine Drive, Kochi, Kerala'),
('CUST-003', 'Rahul Verma',    '1980-01-30', '9811122233', 'rahul.verma@example.com',   '8 Connaught Place, New Delhi'),
('CUST-004', 'Sneha Iyer',     '1995-06-17', '9790011223', 'sneha.iyer@example.com',    '27 Anna Salai, Chennai, Tamil Nadu'),
('CUST-005', 'Mohammed Faisal','1985-11-05', '9900123456', 'faisal.m@example.com',      '3 Banjara Hills, Hyderabad, Telangana'),
('CUST-006', 'Kavita Deshmukh','1978-02-14', '9922334455', 'kavita.d@example.com',      '19 FC Road, Pune, Maharashtra');

-- ---------------------------------------------------------------------
-- Insurance products (5, one inactive)
-- ---------------------------------------------------------------------
INSERT INTO insurance_product (product_code, product_name, insurance_type, description, base_premium, active) VALUES
('PRD-HLTH', 'Family Health Shield',  'HEALTH', 'Hospitalisation cover for individuals and families',  10000.00, TRUE),
('PRD-MOTR', 'Comprehensive Motor',   'MOTOR',  'Own damage and third-party cover for private cars',     8000.00, TRUE),
('PRD-HOME', 'Home Secure',           'HOME',   'Fire, theft and natural calamity cover for homes',      6000.00, TRUE),
('PRD-TRVL', 'Travel Companion',      'TRAVEL', 'Short-term domestic and international travel cover',    1500.00, TRUE),
('PRD-LEGC', 'Classic Term Plan',     'LIFE',   'Legacy product - closed to new policies',               9000.00, FALSE);

-- ---------------------------------------------------------------------
-- Policies (8): ACTIVE x5, EXPIRED x2, CANCELLED x1
-- ---------------------------------------------------------------------
INSERT INTO policy (policy_number, customer_id, product_id, start_date, end_date, premium_amount, sum_insured, policy_status) VALUES
('POL-2026-0001', 1, 1, '2026-03-01', '2027-02-28', 12000.00,  500000.00, 'ACTIVE'),
('POL-2026-0002', 2, 2, '2026-06-15', '2027-06-14',  8500.00,  600000.00, 'ACTIVE'),
('POL-2025-0003', 3, 3, '2025-01-10', '2026-01-09',  6500.00, 2500000.00, 'EXPIRED'),
('POL-2025-0004', 4, 1, '2025-04-01', '2026-03-31', 11000.00,  400000.00, 'EXPIRED'),
('POL-2026-0005', 5, 4, '2026-11-20', '2026-12-20',  1800.00,  300000.00, 'ACTIVE'),
('POL-2026-0006', 1, 2, '2026-01-05', '2027-01-04',  9000.00,  700000.00, 'ACTIVE'),
('POL-2026-0007', 6, 3, '2026-02-01', '2027-01-31',  6200.00, 3000000.00, 'CANCELLED'),
('POL-2026-0008', 2, 1, '2026-09-01', '2027-08-31', 13500.00,  800000.00, 'ACTIVE');

-- ---------------------------------------------------------------------
-- Claims (7): SUBMITTED x2, UNDER_REVIEW x2, APPROVED, REJECTED, SETTLED
-- Policy 7 (cancelled) has NO claims -> safe to delete in delete test.
-- Policy 3 has a claim -> delete must be BLOCKED.
-- ---------------------------------------------------------------------
INSERT INTO claim (claim_number, policy_id, incident_date, claim_date, claimed_amount, approved_amount, claim_status, remarks) VALUES
('CLM-2026-0001', 1, '2026-05-10', '2026-05-12',  45000.00, 40000.00, 'APPROVED',     'Hospitalisation - partial approval as per policy limits'),
('CLM-2026-0002', 2, '2026-08-02', '2026-08-03',  60000.00,     NULL, 'UNDER_REVIEW', 'Front bumper and headlight damage; surveyor assigned'),
('CLM-2025-0003', 3, '2025-07-19', '2025-07-21', 150000.00,     0.00, 'REJECTED',     'Damage excluded under policy terms'),
('CLM-2026-0004', 4, '2025-12-11', '2025-12-15',  30000.00, 30000.00, 'SETTLED',      'Settled in full'),
('CLM-2026-0005', 6, '2026-10-05', '2026-10-06',  25000.00,     NULL, 'SUBMITTED',    'Windshield replacement'),
('CLM-2026-0006', 5, '2026-11-28', '2026-11-30',  18000.00,     NULL, 'UNDER_REVIEW', 'Lost baggage on international trip'),
('CLM-2026-0007', 8, '2026-10-20', '2026-10-22',  22000.00,     NULL, 'SUBMITTED',    'Outpatient surgery expenses');

-- ---------------------------------------------------------------------
-- Claim documents (12): metadata only - PENDING / VERIFIED / REJECTED
-- ---------------------------------------------------------------------
INSERT INTO claim_document (claim_id, document_type, document_reference, received_date, verification_status, remarks) VALUES
(1, 'Hospital Bill',        'DOC-HB-0001',   '2026-05-12', 'VERIFIED', 'Original bill checked'),
(1, 'Discharge Summary',    'DOC-DS-0001',   '2026-05-13', 'VERIFIED', NULL),
(2, 'Surveyor Report',      'DOC-SR-0002',   '2026-08-06', 'VERIFIED', NULL),
(2, 'Repair Estimate',      'DOC-RE-0002',   '2026-08-04', 'PENDING',  'Awaiting garage stamp'),
(3, 'Police Report',        'DOC-PR-0003',   '2025-07-22', 'REJECTED', 'Report does not match incident'),
(4, 'Hospital Bill',        'DOC-HB-0004',   '2025-12-15', 'VERIFIED', NULL),
(4, 'Discharge Summary',    'DOC-DS-0004',   '2025-12-16', 'VERIFIED', NULL),
(5, 'Photographs of Damage','DOC-PH-0005',   '2026-10-06', 'PENDING',  NULL),
(5, 'Repair Estimate',      'DOC-RE-0005',   NULL,         'PENDING',  'Not yet received'),
(6, 'Airline Baggage Report','DOC-BR-0006',  '2026-11-30', 'PENDING',  NULL),
(7, 'Hospital Bill',        'DOC-HB-0007',   '2026-10-22', 'PENDING',  NULL),
(7, 'Doctor Prescription',  'DOC-DP-0007',   '2026-10-22', 'VERIFIED', NULL);