-- V1__init.sql : core schema for SGMS
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE members (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE REFERENCES users(id) ON DELETE SET NULL,
    membership_number VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(40),
    email VARCHAR(150),
    address VARCHAR(255),
    registration_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, EXIT_PENDING, EXITED, SUSPENDED
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE member_slots (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    slot_number INT NOT NULL,
    monthly_amount NUMERIC(14,2) NOT NULL DEFAULT 10000.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (member_id, slot_number)
);

CREATE TABLE system_settings (
    id BIGSERIAL PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    updated_by BIGINT REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE savings_payments (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES members(id),
    slot_id BIGINT NOT NULL REFERENCES member_slots(id),
    contribution_month DATE NOT NULL, -- first day of month
    expected_amount NUMERIC(14,2) NOT NULL,
    paid_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'UNPAID', -- UNPAID, PENDING_VERIFICATION, VERIFIED, REJECTED, PARTIALLY_PAID
    payment_method VARCHAR(50),
    reference VARCHAR(80) UNIQUE,
    notes VARCHAR(500),
    submitted_by BIGINT REFERENCES users(id),
    verified_by BIGINT REFERENCES users(id),
    verified_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_slot_month UNIQUE (slot_id, contribution_month)
);

CREATE TABLE payment_proofs (
    id BIGSERIAL PRIMARY KEY,
    savings_payment_id BIGINT REFERENCES savings_payments(id) ON DELETE CASCADE,
    loan_repayment_id BIGINT, -- FK added later
    uploaded_by BIGINT NOT NULL REFERENCES users(id),
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100),
    file_size BIGINT,
    storage_path VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
    reviewer_note VARCHAR(500),
    reviewed_by BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE loans (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES members(id),
    loan_number VARCHAR(40) NOT NULL UNIQUE,
    principal_amount NUMERIC(14,2) NOT NULL,
    interest_rate_monthly NUMERIC(6,4) NOT NULL DEFAULT 0.1000, -- 10%
    purpose VARCHAR(500),
    application_date DATE NOT NULL DEFAULT CURRENT_DATE,
    repayment_period_months INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED', -- SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, DISBURSED, COMPLETED
    guarantor_names VARCHAR(500),
    supporting_document_path VARCHAR(500),
    approved_by BIGINT REFERENCES users(id),
    approved_at TIMESTAMPTZ,
    disbursed_by BIGINT REFERENCES users(id),
    disbursed_at TIMESTAMPTZ,
    due_date DATE,
    total_interest_expected NUMERIC(14,2) NOT NULL DEFAULT 0,
    total_payable NUMERIC(14,2) NOT NULL DEFAULT 0,
    outstanding_principal NUMERIC(14,2) NOT NULL DEFAULT 0,
    outstanding_interest NUMERIC(14,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE loan_repayments (
    id BIGSERIAL PRIMARY KEY,
    loan_id BIGINT NOT NULL REFERENCES loans(id),
    receipt_number VARCHAR(60) NOT NULL UNIQUE,
    payment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    amount NUMERIC(14,2) NOT NULL,
    principal_component NUMERIC(14,2) NOT NULL DEFAULT 0,
    interest_component NUMERIC(14,2) NOT NULL DEFAULT 0,
    payment_method VARCHAR(50),
    reference VARCHAR(80),
    recorded_by BIGINT REFERENCES users(id),
    notes VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE payment_proofs
    ADD CONSTRAINT fk_payment_proofs_loan_repayment
    FOREIGN KEY (loan_repayment_id) REFERENCES loan_repayments(id) ON DELETE CASCADE;

CREATE TABLE loan_interest_records (
    id BIGSERIAL PRIMARY KEY,
    loan_id BIGINT NOT NULL REFERENCES loans(id),
    period_month DATE NOT NULL,
    interest_amount NUMERIC(14,2) NOT NULL,
    paid_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'DUE', -- DUE, PAID, PARTIAL
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (loan_id, period_month)
);

CREATE TABLE fines (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES members(id),
    fine_type VARCHAR(50) NOT NULL, -- EXIT_FINE, LATE_PAYMENT, OTHER
    amount NUMERIC(14,2) NOT NULL,
    reason VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, PAID, WAIVED
    issued_by BIGINT REFERENCES users(id),
    issued_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at TIMESTAMPTZ
);

CREATE TABLE exit_requests (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES members(id),
    request_date DATE NOT NULL DEFAULT CURRENT_DATE,
    reason VARCHAR(500),
    total_savings NUMERIC(14,2) NOT NULL DEFAULT 0,
    outstanding_loan_principal NUMERIC(14,2) NOT NULL DEFAULT 0,
    outstanding_interest NUMERIC(14,2) NOT NULL DEFAULT 0,
    unpaid_obligations NUMERIC(14,2) NOT NULL DEFAULT 0,
    exit_fine NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_settlement NUMERIC(14,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, SETTLED
    reviewed_by BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    review_note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE financial_transactions (
    id BIGSERIAL PRIMARY KEY,
    tx_ref VARCHAR(60) NOT NULL UNIQUE,
    tx_type VARCHAR(50) NOT NULL, -- SAVINGS_DEPOSIT, LOAN_DISBURSEMENT, LOAN_REPAYMENT, INTEREST_PAYMENT, FINE_PAYMENT, EXPENSE, WITHDRAWAL, ADJUSTMENT, REVERSAL
    direction VARCHAR(10) NOT NULL, -- IN, OUT
    amount NUMERIC(14,2) NOT NULL,
    member_id BIGINT REFERENCES members(id),
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    description VARCHAR(500),
    recorded_by BIGINT REFERENCES users(id),
    reversed_of BIGINT REFERENCES financial_transactions(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    tx_id BIGINT UNIQUE REFERENCES financial_transactions(id),
    category VARCHAR(100) NOT NULL,
    amount NUMERIC(14,2) NOT NULL,
    description VARCHAR(500),
    expense_date DATE NOT NULL DEFAULT CURRENT_DATE,
    recorded_by BIGINT REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    member_id BIGINT REFERENCES members(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(30) NOT NULL DEFAULT 'IN_APP', -- IN_APP, EMAIL, SMS
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE announcements (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    audience VARCHAR(30) NOT NULL DEFAULT 'ALL', -- ALL, MEMBERS, OFFICIALS
    published_by BIGINT REFERENCES users(id),
    published_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE meetings (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    meeting_date TIMESTAMPTZ NOT NULL,
    location VARCHAR(255),
    agenda TEXT,
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE meeting_minutes (
    id BIGSERIAL PRIMARY KEY,
    meeting_id BIGINT NOT NULL UNIQUE REFERENCES meetings(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    recorded_by BIGINT REFERENCES users(id),
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_user_id BIGINT REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    details TEXT,
    ip_address VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_members_user_id ON members(user_id);
CREATE INDEX idx_members_status ON members(status);
CREATE INDEX idx_slots_member ON member_slots(member_id);
CREATE INDEX idx_savings_member_month ON savings_payments(member_id, contribution_month);
CREATE INDEX idx_savings_status ON savings_payments(status);
CREATE INDEX idx_loans_member ON loans(member_id);
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_tx_member ON financial_transactions(member_id);
CREATE INDEX idx_tx_created ON financial_transactions(created_at);
CREATE INDEX idx_notifications_user ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_member ON notifications(member_id, is_read);
CREATE INDEX idx_audit_actor ON audit_logs(actor_user_id);
CREATE INDEX idx_audit_created ON audit_logs(created_at);

-- Seed roles
INSERT INTO roles (name, description) VALUES
('ADMINISTRATOR', 'Full system access'),
('CHAIRPERSON', 'Leadership and approvals'),
('SECRETARY', 'Records and communications'),
('TREASURER', 'Financial operations'),
('MEMBER', 'Personal member access');

-- Seed system settings
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('DEFAULT_SLOT_AMOUNT', '10000', 'Default monthly contribution per slot (UGX)'),
('LOAN_INTEREST_RATE_MONTHLY', '0.10', 'Default monthly loan interest rate (10%)'),
('SAVINGS_OPEN_DAY', '15', 'Day of month savings window opens'),
('SAVINGS_CLOSE_DAY', '18', 'Day of month savings window closes'),
('EXIT_FINE_DEFAULT', '20000', 'Default exit fine (UGX)'),
('CURRENCY', 'UGX', 'System currency');

-- Default admin is seeded by the application on startup when no admin exists.
-- See DataInitializer. This avoids embedding a brittle password hash in SQL migrations.
