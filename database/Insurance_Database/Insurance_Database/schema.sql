DROP DATABASE IF EXISTS insurance_db;
CREATE DATABASE insurance_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE insurance_db;

-- ---------------------------------------------------------------------
-- 1. customer
-- ---------------------------------------------------------------------
CREATE TABLE customer (
    customer_id    BIGINT        NOT NULL AUTO_INCREMENT,
    customer_code  VARCHAR(20)   NOT NULL,
    full_name      VARCHAR(100)  NOT NULL,
    date_of_birth  DATE          NOT NULL,
    phone          VARCHAR(10)   NULL,
    email          VARCHAR(100)  NULL,         -- UNIQUE still allows several NULLs
    address        VARCHAR(255)  NULL,
    PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_code  UNIQUE (customer_code),
    CONSTRAINT uq_customer_email UNIQUE (email)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. insurance_product
-- ---------------------------------------------------------------------
CREATE TABLE insurance_product (
    product_id      BIGINT         NOT NULL AUTO_INCREMENT,
    product_code    VARCHAR(20)    NOT NULL,
    product_name    VARCHAR(100)   NOT NULL,
    insurance_type  VARCHAR(50)    NOT NULL,
    description     VARCHAR(255)   NULL,
    base_premium    DECIMAL(12,2)  NOT NULL,
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    PRIMARY KEY (product_id),
    CONSTRAINT uq_product_code UNIQUE (product_code),
    CONSTRAINT chk_product_premium CHECK (base_premium >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. policy   (many policies -> 1 customer, many policies -> 1 product)
-- ---------------------------------------------------------------------
CREATE TABLE policy (
    policy_id       BIGINT         NOT NULL AUTO_INCREMENT,
    policy_number   VARCHAR(30)    NOT NULL,
    customer_id     BIGINT         NOT NULL,
    product_id      BIGINT         NOT NULL,
    start_date      DATE           NOT NULL,
    end_date        DATE           NOT NULL,
    premium_amount  DECIMAL(12,2)  NOT NULL,
    sum_insured     DECIMAL(14,2)  NOT NULL,
    policy_status   VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (policy_id),
    CONSTRAINT uq_policy_number UNIQUE (policy_number),
    CONSTRAINT fk_policy_customer FOREIGN KEY (customer_id)
        REFERENCES customer (customer_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_policy_product FOREIGN KEY (product_id)
        REFERENCES insurance_product (product_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_policy_dates   CHECK (end_date > start_date),
    CONSTRAINT chk_policy_premium CHECK (premium_amount >= 0),
    CONSTRAINT chk_policy_sum     CHECK (sum_insured > 0),
    CONSTRAINT chk_policy_status  CHECK (policy_status IN ('ACTIVE','EXPIRED','CANCELLED'))
) ENGINE=InnoDB;

CREATE INDEX idx_policy_customer ON policy (customer_id);
CREATE INDEX idx_policy_product  ON policy (product_id);
CREATE INDEX idx_policy_status   ON policy (policy_status);

-- ---------------------------------------------------------------------
-- 4. claim   (many claims -> 1 policy)
--    RESTRICT on policy: a policy that has claims can NOT be deleted.
-- ---------------------------------------------------------------------
CREATE TABLE claim (
    claim_id         BIGINT         NOT NULL AUTO_INCREMENT,
    claim_number     VARCHAR(30)    NOT NULL,
    policy_id        BIGINT         NOT NULL,
    incident_date    DATE           NOT NULL,
    claim_date       DATE           NOT NULL,
    claimed_amount   DECIMAL(14,2)  NOT NULL,
    approved_amount  DECIMAL(14,2)  NULL,          -- optional: empty until decided
    claim_status     VARCHAR(20)    NOT NULL DEFAULT 'SUBMITTED',
    remarks          VARCHAR(255)   NULL,
    PRIMARY KEY (claim_id),
    CONSTRAINT uq_claim_number UNIQUE (claim_number),
    CONSTRAINT fk_claim_policy FOREIGN KEY (policy_id)
        REFERENCES policy (policy_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_claim_dates    CHECK (claim_date >= incident_date),
    CONSTRAINT chk_claim_claimed  CHECK (claimed_amount > 0),
    CONSTRAINT chk_claim_approved CHECK (approved_amount IS NULL OR approved_amount >= 0),
    CONSTRAINT chk_claim_status   CHECK (claim_status IN
        ('SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','SETTLED'))
) ENGINE=InnoDB;

CREATE INDEX idx_claim_policy ON claim (policy_id);
CREATE INDEX idx_claim_status ON claim (claim_status);

-- ---------------------------------------------------------------------
-- 5. claim_document   (many documents -> 1 claim)  METADATA ONLY
--    CASCADE: deleting a claim removes its document metadata.
-- ---------------------------------------------------------------------
CREATE TABLE claim_document (
    document_id         BIGINT        NOT NULL AUTO_INCREMENT,
    claim_id            BIGINT        NOT NULL,
    document_type       VARCHAR(50)   NOT NULL,
    document_reference  VARCHAR(100)  NOT NULL,
    received_date       DATE          NULL,        -- optional: NULL until received
    verification_status VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    remarks             VARCHAR(255)  NULL,
    PRIMARY KEY (document_id),
    CONSTRAINT fk_document_claim FOREIGN KEY (claim_id)
        REFERENCES claim (claim_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_document_status CHECK (verification_status IN
        ('PENDING','VERIFIED','REJECTED'))
) ENGINE=InnoDB;

CREATE INDEX idx_document_claim  ON claim_document (claim_id);
CREATE INDEX idx_document_status ON claim_document (verification_status);

-- ---------------------------------------------------------------------
-- OPTIONAL safety net: enforce "incident date within policy period"
-- at database level too. The backend service should still check this
-- first so the UI gets a friendly JSON error.
-- ---------------------------------------------------------------------
DELIMITER $$

CREATE TRIGGER trg_claim_before_insert
BEFORE INSERT ON claim
FOR EACH ROW
BEGIN
    DECLARE p_start DATE;
    DECLARE p_end   DATE;
    SELECT start_date, end_date INTO p_start, p_end
      FROM policy WHERE policy_id = NEW.policy_id;
    IF NEW.incident_date < p_start OR NEW.incident_date > p_end THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Incident date is outside the policy period';
    END IF;
END$$

CREATE TRIGGER trg_claim_before_update
BEFORE UPDATE ON claim
FOR EACH ROW
BEGIN
    DECLARE p_start DATE;
    DECLARE p_end   DATE;
    SELECT start_date, end_date INTO p_start, p_end
      FROM policy WHERE policy_id = NEW.policy_id;
    IF NEW.incident_date < p_start OR NEW.incident_date > p_end THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Incident date is outside the policy period';
    END IF;
END$$

DELIMITER ;