-- ============================================================
-- Distributed Merchant Payment Platform
-- Database Schema v2.1  |  PostgreSQL 14+
--
-- Sections:
--   1.  ENUM types
--   2.  Core tables  (merchants, customers, payment_methods,
--                     payments, transactions, refunds,
--                     webhooks, webhook_events)
--   3.  Auth tables  (merchant_users, merchant_user_sessions)
--   4.  Indexes
--   5.  Triggers     (auto updated_at)
--   6.  Business-rule constraints
--   7.  Table & column comments
--   8.  Seed data    (dev / testing only)
--
-- Usage:
--   psql -U <user> -d <database> -f payment_schema_v2.sql
--
-- ⚠️  Seed data in Section 8 is for local development only.
--     Never run against a production database.
-- ============================================================


-- ============================================================
-- SECTION 1: ENUM TYPES
-- ============================================================

CREATE TYPE merchant_status      AS ENUM ('active', 'suspended', 'closed');
CREATE TYPE payment_status       AS ENUM ('pending', 'processing', 'succeeded', 'failed', 'cancelled', 'refunded');
CREATE TYPE refund_status        AS ENUM ('pending', 'processing', 'succeeded', 'failed');
CREATE TYPE transaction_status   AS ENUM ('pending', 'succeeded', 'failed');
CREATE TYPE delivery_status      AS ENUM ('pending', 'delivered', 'failed');
CREATE TYPE payment_method_type  AS ENUM ('card', 'bank_transfer', 'wallet', 'swish');
CREATE TYPE user_role            AS ENUM ('owner', 'admin', 'member');  -- NEW: merchant user roles


-- ============================================================
-- SECTION 2: CORE TABLES
-- ============================================================

-- ------------------------------------------------------------
-- merchants
-- The business entity. One merchant = one account on the platform
-- (equivalent to a Stripe Account or Swish merchant number).
-- ------------------------------------------------------------
CREATE TABLE merchants (
    id             UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name           VARCHAR(255)    NOT NULL,
    email          VARCHAR(255)    UNIQUE NOT NULL,
    api_key        VARCHAR(255)    UNIQUE NOT NULL,
    webhook_secret VARCHAR(255),
    status         merchant_status NOT NULL DEFAULT 'active',
    metadata       JSONB,
    created_at     TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- customers
-- The end-customers of a merchant. Scoped per merchant —
-- the same natural person shopping at two different merchants
-- gets two separate rows.
-- ------------------------------------------------------------
CREATE TABLE customers (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id UUID         NOT NULL REFERENCES merchants(id) ON DELETE RESTRICT,
    email       VARCHAR(255),
    phone       VARCHAR(50),
    name        VARCHAR(255),
    metadata    JSONB,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_customers_merchant_email UNIQUE (merchant_id, email)
);

-- ------------------------------------------------------------
-- payment_methods
-- Stored payment instruments belonging to a customer.
-- token = third-party gateway vault token (Stripe / Swish / Adyen).
-- NEVER store raw card numbers here.
-- Soft-delete via deleted_at so historical payment FKs stay intact.
-- ------------------------------------------------------------
CREATE TABLE payment_methods (
    id           UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id  UUID                NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
    type         payment_method_type NOT NULL,
    provider     VARCHAR(100),
    token        VARCHAR(255)        NOT NULL,   -- gateway vault token, NOT a raw card number
    last4        VARCHAR(4),
    expiry_month SMALLINT            CHECK (expiry_month BETWEEN 1 AND 12),
    expiry_year  SMALLINT            CHECK (expiry_year >= 2000),
    is_default   BOOLEAN             NOT NULL DEFAULT FALSE,
    deleted_at   TIMESTAMPTZ,
    created_at   TIMESTAMPTZ         NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- payments
-- Core business table. amount is stored in the smallest currency
-- unit (e.g. öre for SEK, cents for USD) to avoid float precision.
-- idempotency_key prevents duplicate charges on network retries.
-- ------------------------------------------------------------
CREATE TABLE payments (
    id                UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id       UUID           NOT NULL REFERENCES merchants(id) ON DELETE RESTRICT,
    customer_id       UUID           REFERENCES customers(id) ON DELETE RESTRICT,
    payment_method_id UUID           REFERENCES payment_methods(id) ON DELETE RESTRICT,
    idempotency_key   VARCHAR(255),
    amount            BIGINT         NOT NULL CHECK (amount > 0),
    currency          CHAR(3)        NOT NULL CHECK (currency = UPPER(currency)),
    status            payment_status NOT NULL DEFAULT 'pending',
    description       TEXT,
    paid_at           TIMESTAMPTZ,
    metadata          JSONB,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_payments_merchant_idempotency UNIQUE (merchant_id, idempotency_key)
);

-- ------------------------------------------------------------
-- transactions
-- One payment can have multiple transaction rows (e.g. first
-- attempt fails, retry succeeds). Stores the raw gateway response
-- for debugging and reconciliation.
-- ------------------------------------------------------------
CREATE TABLE transactions (
    id                      UUID               PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id              UUID               NOT NULL REFERENCES payments(id) ON DELETE RESTRICT,
    provider                VARCHAR(100),
    provider_transaction_id VARCHAR(255),
    status                  transaction_status NOT NULL DEFAULT 'pending',
    amount                  BIGINT,
    currency                CHAR(3)            CHECK (currency IS NULL OR currency = UPPER(currency)),
    response_code           VARCHAR(50),
    response_message        TEXT,
    raw_response            JSONB,
    processed_at            TIMESTAMPTZ,
    created_at              TIMESTAMPTZ        NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- refunds
-- Partial refunds are supported (amount < payment.amount).
-- idempotency_key prevents the same refund being submitted twice.
-- ------------------------------------------------------------
CREATE TABLE refunds (
    id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id      UUID          NOT NULL REFERENCES payments(id) ON DELETE RESTRICT,
    idempotency_key VARCHAR(255),
    amount          BIGINT        NOT NULL CHECK (amount > 0),
    reason          TEXT,
    status          refund_status NOT NULL DEFAULT 'pending',
    refunded_at     TIMESTAMPTZ,
    metadata        JSONB,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_refunds_payment_idempotency UNIQUE (payment_id, idempotency_key)
);

-- ------------------------------------------------------------
-- webhooks
-- Merchant-configured callback URLs. event_types is an array so
-- one URL can subscribe to multiple event types without duplicate rows.
-- ------------------------------------------------------------
CREATE TABLE webhooks (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id UUID        NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
    url         TEXT        NOT NULL,
    event_types TEXT[]      NOT NULL DEFAULT '{}',
    is_active   BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- webhook_events
-- Delivery log for every outbound webhook push. retry_count and
-- next_retry_at drive the exponential back-off retry worker.
-- ------------------------------------------------------------
CREATE TABLE webhook_events (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_id      UUID            NOT NULL REFERENCES webhooks(id) ON DELETE CASCADE,
    event_type      VARCHAR(100)    NOT NULL,
    payload         JSONB           NOT NULL DEFAULT '{}',
    delivery_status delivery_status NOT NULL DEFAULT 'pending',
    retry_count     SMALLINT        NOT NULL DEFAULT 0,
    next_retry_at   TIMESTAMPTZ,
    delivered_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);


-- ============================================================
-- SECTION 3: AUTH TABLES  (new in v2.1)
-- ============================================================

-- ------------------------------------------------------------
-- merchant_users
-- The humans who log into the merchant dashboard.
-- One merchant can have multiple users with different roles.
--
-- password_hash: store only bcrypt / argon2 output, NEVER plaintext.
--   Java/Spring Boot → BCryptPasswordEncoder (strength 12)
--   Node.js          → bcrypt / argon2 package
--   Example hash     → $2b$12$... (bcrypt, 60 chars)
-- ------------------------------------------------------------
CREATE TABLE merchant_users (
    id                    UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id           UUID        NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
    email                 VARCHAR(255) UNIQUE NOT NULL,
    password_hash         VARCHAR(255) NOT NULL,
    role                  user_role   NOT NULL DEFAULT 'member',
    is_active             BOOLEAN     NOT NULL DEFAULT TRUE,
    failed_login_attempts SMALLINT    NOT NULL DEFAULT 0,   -- brute-force counter
    locked_until          TIMESTAMPTZ,                      -- temporary lock after N failed attempts
    last_login_at         TIMESTAMPTZ,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- merchant_user_sessions
-- Persisted sessions for "remember me" / refresh token flows.
-- token_hash: store SHA-256 of the actual token — send the raw
-- token to the client, keep only the hash in the DB so a DB
-- breach cannot replay sessions.
-- ------------------------------------------------------------
CREATE TABLE merchant_user_sessions (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES merchant_users(id) ON DELETE CASCADE,
    token_hash VARCHAR(255) UNIQUE NOT NULL,   -- SHA-256 of the raw session token
    expires_at TIMESTAMPTZ NOT NULL,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


-- ============================================================
-- SECTION 4: INDEXES
-- ============================================================

-- merchants
CREATE INDEX idx_merchants_status              ON merchants(status);

-- customers
CREATE INDEX idx_customers_merchant            ON customers(merchant_id);

-- payment_methods
CREATE INDEX idx_pm_customer                   ON payment_methods(customer_id);
CREATE INDEX idx_pm_customer_default           ON payment_methods(customer_id) WHERE is_default = TRUE;

-- payments
CREATE INDEX idx_payments_merchant             ON payments(merchant_id);
CREATE INDEX idx_payments_customer             ON payments(customer_id);
CREATE INDEX idx_payments_status               ON payments(status);
CREATE INDEX idx_payments_created_at           ON payments(created_at DESC);
CREATE INDEX idx_payments_merchant_status      ON payments(merchant_id, status);
CREATE INDEX idx_payments_merchant_time        ON payments(merchant_id, created_at DESC);

-- transactions
CREATE INDEX idx_transactions_payment          ON transactions(payment_id);
CREATE INDEX idx_transactions_status           ON transactions(status);

-- refunds
CREATE INDEX idx_refunds_payment               ON refunds(payment_id);
CREATE INDEX idx_refunds_status                ON refunds(status);

-- webhooks
CREATE INDEX idx_webhooks_merchant             ON webhooks(merchant_id);
CREATE INDEX idx_webhooks_active               ON webhooks(merchant_id) WHERE is_active = TRUE;

-- webhook_events
CREATE INDEX idx_we_webhook                    ON webhook_events(webhook_id);
CREATE INDEX idx_we_delivery_status            ON webhook_events(delivery_status);
CREATE INDEX idx_we_next_retry                 ON webhook_events(next_retry_at) WHERE delivery_status = 'pending';

-- merchant_users
CREATE INDEX idx_merchant_users_merchant       ON merchant_users(merchant_id);
CREATE INDEX idx_merchant_users_email          ON merchant_users(email);
CREATE INDEX idx_merchant_users_active         ON merchant_users(merchant_id) WHERE is_active = TRUE;

-- merchant_user_sessions
CREATE INDEX idx_sessions_user                 ON merchant_user_sessions(user_id);
CREATE INDEX idx_sessions_expires              ON merchant_user_sessions(expires_at);


-- ============================================================
-- SECTION 5: AUTO-UPDATE updated_at TRIGGER
-- ============================================================

CREATE OR REPLACE FUNCTION trigger_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_merchants_updated_at
    BEFORE UPDATE ON merchants
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();

CREATE TRIGGER trg_customers_updated_at
    BEFORE UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();

CREATE TRIGGER trg_payments_updated_at
    BEFORE UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();

CREATE TRIGGER trg_refunds_updated_at
    BEFORE UPDATE ON refunds
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();

CREATE TRIGGER trg_webhooks_updated_at
    BEFORE UPDATE ON webhooks
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();

CREATE TRIGGER trg_merchant_users_updated_at
    BEFORE UPDATE ON merchant_users
    FOR EACH ROW EXECUTE FUNCTION trigger_set_updated_at();


-- ============================================================
-- SECTION 6: BUSINESS-RULE CONSTRAINTS
-- ============================================================

-- payments: paid_at must be set when status = succeeded
ALTER TABLE payments ADD CONSTRAINT chk_paid_at
    CHECK (
        (status = 'succeeded' AND paid_at IS NOT NULL)
        OR status != 'succeeded'
    );

-- refunds: refunded_at must be set when status = succeeded
ALTER TABLE refunds ADD CONSTRAINT chk_refunded_at
    CHECK (
        (status = 'succeeded' AND refunded_at IS NOT NULL)
        OR status != 'succeeded'
    );

-- merchant_users: locked_until only makes sense alongside failed attempts
ALTER TABLE merchant_users ADD CONSTRAINT chk_lock_requires_attempts
    CHECK (locked_until IS NULL OR failed_login_attempts > 0);


-- ============================================================
-- SECTION 7: TABLE & COLUMN COMMENTS
-- ============================================================

COMMENT ON TABLE merchants                IS 'Business entity — equivalent to a Stripe Account or Swish merchant number';
COMMENT ON TABLE customers                IS 'End-customers of a merchant. Merchant-scoped: same person at two merchants = two rows';
COMMENT ON TABLE payment_methods          IS 'Stored payment instruments. token = gateway vault token, never a raw card number';
COMMENT ON TABLE payments                 IS 'Core payment orders. amount in smallest currency unit (öre for SEK, cents for USD)';
COMMENT ON TABLE transactions             IS 'Per-attempt gateway interaction log. One payment can have multiple transactions (retries)';
COMMENT ON TABLE refunds                  IS 'Refund records. Partial refunds supported (amount < payment.amount)';
COMMENT ON TABLE webhooks                 IS 'Merchant webhook endpoints. event_types[] lets one URL subscribe to multiple events';
COMMENT ON TABLE webhook_events           IS 'Outbound webhook delivery log with exponential back-off retry support';
COMMENT ON TABLE merchant_users           IS 'Humans who log into the merchant dashboard. One merchant can have multiple users';
COMMENT ON TABLE merchant_user_sessions   IS 'Persisted sessions for remember-me / refresh-token flows';

COMMENT ON COLUMN payments.idempotency_key        IS 'Client-generated unique key. Prevents duplicate charges on network retries';
COMMENT ON COLUMN payments.amount                 IS 'Smallest currency unit (öre / cents). Never use float for money';
COMMENT ON COLUMN payment_methods.token           IS 'Third-party gateway vault token. Storing raw card numbers here is a PCI violation';
COMMENT ON COLUMN transactions.raw_response       IS 'Full gateway JSON response. For debugging only — not used in business logic';
COMMENT ON COLUMN webhook_events.retry_count      IS 'Number of delivery attempts so far. Recommend hard-stop at 5';
COMMENT ON COLUMN webhook_events.next_retry_at    IS 'Next retry time. Suggested back-off: 1 min → 5 min → 30 min → 2 h → 12 h';
COMMENT ON COLUMN merchants.webhook_secret        IS 'HMAC-SHA256 signing secret. Merchants verify webhook authenticity with this';
COMMENT ON COLUMN merchant_users.password_hash    IS 'bcrypt / argon2 hash only. NEVER store plaintext passwords';
COMMENT ON COLUMN merchant_users.failed_login_attempts IS 'Brute-force counter. Reset to 0 on successful login';
COMMENT ON COLUMN merchant_users.locked_until     IS 'Account locked until this timestamp after too many failed login attempts';
COMMENT ON COLUMN merchant_user_sessions.token_hash IS 'SHA-256 of the raw session token. Raw token lives only on the client';


-- ============================================================
-- SECTION 8: SEED DATA  (dev / testing only)
-- ============================================================
-- ⚠️  DO NOT run this section in production.
--
-- Fixed UUIDs are used throughout so you can hard-code them
-- in your API client / Postman collection and always get
-- predictable results.
--
-- Test credentials
--   Merchant owner login
--     email:    owner@techshop.dev
--     password: Dev@1234!
--     hash below is bcrypt strength-12 of "Dev@1234!"
--
--   Merchant member login
--     email:    staff@techshop.dev
--     password: Staff@1234!
--
-- API key for all requests:  sk_test_techshop_api_key_001
-- ============================================================

-- ── Fixed UUIDs (copy-paste into Postman / curl) ────────────
--
--  merchant          : a0000000-0000-0000-0000-000000000001
--  merchant_user (owner)  : b0000000-0000-0000-0000-000000000001
--  merchant_user (member) : b0000000-0000-0000-0000-000000000002
--  customer 1        : c0000000-0000-0000-0000-000000000001
--  customer 2        : c0000000-0000-0000-0000-000000000002
--  payment_method 1  : d0000000-0000-0000-0000-000000000001  (card, default)
--  payment_method 2  : d0000000-0000-0000-0000-000000000002  (swish)
--  payment (succeeded): e0000000-0000-0000-0000-000000000001
--  payment (pending) : e0000000-0000-0000-0000-000000000002
--  payment (failed)  : e0000000-0000-0000-0000-000000000003
--  payment (refunded): e0000000-0000-0000-0000-000000000004
--  transaction 1     : f0000000-0000-0000-0000-000000000001
--  transaction 2     : f0000000-0000-0000-0000-000000000002
--  transaction 3     : f0000000-0000-0000-0000-000000000003  (failed attempt)
--  transaction 4     : f0000000-0000-0000-0000-000000000004  (retry, succeeded)
--  refund 1          : f1000000-0000-0000-0000-000000000001
--  webhook           : f2000000-0000-0000-0000-000000000001
--  webhook_event 1   : f3000000-0000-0000-0000-000000000001
--  webhook_event 2   : f3000000-0000-0000-0000-000000000002
-- ─────────────────────────────────────────────────────────────

BEGIN;

-- ── 1. Merchant ───────────────────────────────────────────────
INSERT INTO merchants (id, name, email, api_key, webhook_secret, status, metadata)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'TechShop Sweden AB',
    'billing@techshop.dev',
    'sk_test_techshop_api_key_001',
    'whsec_test_techshop_secret_001',
    'active',
    '{"industry": "e-commerce", "country": "SE", "plan": "growth"}'
);

-- ── 2. Merchant users ─────────────────────────────────────────
-- Owner  — password: Dev@1234!
-- Hash generated with: bcrypt("Dev@1234!", rounds=12)
INSERT INTO merchant_users (id, merchant_id, email, password_hash, role, is_active)
VALUES (
    'b0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'owner@techshop.dev',
    '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4oK4PkYo2y',
    'owner',
    TRUE
);

-- Member — password: Staff@1234!
INSERT INTO merchant_users (id, merchant_id, email, password_hash, role, is_active)
VALUES (
    'b0000000-0000-0000-0000-000000000002',
    'a0000000-0000-0000-0000-000000000001',
    'staff@techshop.dev',
    '$2b$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    'member',
    TRUE
);

-- ── 3. Customers ──────────────────────────────────────────────
INSERT INTO customers (id, merchant_id, email, phone, name)
VALUES
    (
        'c0000000-0000-0000-0000-000000000001',
        'a0000000-0000-0000-0000-000000000001',
        'alice@example.com',
        '+46701234567',
        'Alice Svensson'
    ),
    (
        'c0000000-0000-0000-0000-000000000002',
        'a0000000-0000-0000-0000-000000000001',
        'bob@example.com',
        '+46709876543',
        'Bob Lindqvist'
    );

-- ── 4. Payment methods ────────────────────────────────────────
-- Alice's Visa card (default)
INSERT INTO payment_methods (id, customer_id, type, provider, token, last4, expiry_month, expiry_year, is_default)
VALUES (
    'd0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'card',
    'stripe',
    'tok_visa_test_4242424242424242',
    '4242',
    12,
    2027,
    TRUE
);

-- Bob's Swish
INSERT INTO payment_methods (id, customer_id, type, provider, token, is_default)
VALUES (
    'd0000000-0000-0000-0000-000000000002',
    'c0000000-0000-0000-0000-000000000002',
    'swish',
    'swish',
    'swish_token_test_46709876543',
    TRUE
);

-- ── 5. Payments ───────────────────────────────────────────────
-- Payment 1: succeeded  (Alice paid 599.00 SEK for a keyboard)
INSERT INTO payments (id, merchant_id, customer_id, payment_method_id, idempotency_key, amount, currency, status, description, paid_at, metadata)
VALUES (
    'e0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'd0000000-0000-0000-0000-000000000001',
    'idem_alice_keyboard_001',
    59900,   -- 599.00 SEK in öre
    'SEK',
    'succeeded',
    'Mechanical keyboard – Cherry MX Blue',
    NOW() - INTERVAL '2 days',
    '{"order_id": "ORD-1001", "product_sku": "KB-MX-BLUE-001"}'
);

-- Payment 2: pending  (Alice about to pay 299.00 SEK for a mouse)
INSERT INTO payments (id, merchant_id, customer_id, payment_method_id, idempotency_key, amount, currency, status, description)
VALUES (
    'e0000000-0000-0000-0000-000000000002',
    'a0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'd0000000-0000-0000-0000-000000000001',
    'idem_alice_mouse_002',
    29900,
    'SEK',
    'pending',
    'Wireless mouse – Logitech MX Master 3'
);

-- Payment 3: failed  (Bob's first Swish attempt failed)
INSERT INTO payments (id, merchant_id, customer_id, payment_method_id, idempotency_key, amount, currency, status, description)
VALUES (
    'e0000000-0000-0000-0000-000000000003',
    'a0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000002',
    'd0000000-0000-0000-0000-000000000002',
    'idem_bob_headset_003',
    89900,
    'SEK',
    'failed',
    'Gaming headset – Sony WH-1000XM5'
);

-- Payment 4: refunded  (Alice returned item, full refund issued)
INSERT INTO payments (id, merchant_id, customer_id, payment_method_id, idempotency_key, amount, currency, status, description, paid_at, metadata)
VALUES (
    'e0000000-0000-0000-0000-000000000004',
    'a0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'd0000000-0000-0000-0000-000000000001',
    'idem_alice_monitor_004',
    199900,
    'SEK',
    'refunded',
    'Monitor – Dell UltraSharp 27"',
    NOW() - INTERVAL '5 days',
    '{"order_id": "ORD-998"}'
);

-- ── 6. Transactions ───────────────────────────────────────────
-- Transaction for payment 1 (succeeded)
INSERT INTO transactions (id, payment_id, provider, provider_transaction_id, status, amount, currency, response_code, response_message, raw_response, processed_at)
VALUES (
    'f0000000-0000-0000-0000-000000000001',
    'e0000000-0000-0000-0000-000000000001',
    'stripe',
    'ch_3PxTest00001',
    'succeeded',
    59900,
    'SEK',
    '00',
    'Approved',
    '{"id": "ch_3PxTest00001", "status": "succeeded", "amount": 59900, "currency": "sek"}',
    NOW() - INTERVAL '2 days'
);

-- Transaction for payment 2 (pending — gateway not called yet)
INSERT INTO transactions (id, payment_id, provider, status)
VALUES (
    'f0000000-0000-0000-0000-000000000002',
    'e0000000-0000-0000-0000-000000000002',
    'stripe',
    'pending'
);

-- Transaction for payment 3: first attempt failed
INSERT INTO transactions (id, payment_id, provider, provider_transaction_id, status, amount, currency, response_code, response_message, raw_response, processed_at)
VALUES (
    'f0000000-0000-0000-0000-000000000003',
    'e0000000-0000-0000-0000-000000000003',
    'swish',
    'swish_err_test_00001',
    'failed',
    89900,
    'SEK',
    'RP06',
    'Insufficient funds',
    '{"errorCode": "RP06", "errorMessage": "Insufficient funds", "id": "swish_err_test_00001"}',
    NOW() - INTERVAL '1 day'
);

-- Transaction for payment 4 (succeeded, then refunded)
INSERT INTO transactions (id, payment_id, provider, provider_transaction_id, status, amount, currency, response_code, response_message, raw_response, processed_at)
VALUES (
    'f0000000-0000-0000-0000-000000000004',
    'e0000000-0000-0000-0000-000000000004',
    'stripe',
    'ch_3PxTest00004',
    'succeeded',
    199900,
    'SEK',
    '00',
    'Approved',
    '{"id": "ch_3PxTest00004", "status": "succeeded", "amount": 199900, "currency": "sek"}',
    NOW() - INTERVAL '5 days'
);

-- ── 7. Refund ─────────────────────────────────────────────────
-- Full refund for payment 4 (monitor return)
INSERT INTO refunds (id, payment_id, idempotency_key, amount, reason, status, refunded_at)
VALUES (
    'f1000000-0000-0000-0000-000000000001',
    'e0000000-0000-0000-0000-000000000004',
    'refund_monitor_001',
    199900,
    'Customer returned item — not as described',
    'succeeded',
    NOW() - INTERVAL '4 days'
);

-- ── 8. Webhook ────────────────────────────────────────────────
INSERT INTO webhooks (id, merchant_id, url, event_types, is_active)
VALUES (
    'f2000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'https://techshop.dev/api/webhooks/payment-platform',
    ARRAY['payment.succeeded', 'payment.failed', 'refund.succeeded'],
    TRUE
);

-- ── 9. Webhook events ─────────────────────────────────────────
-- Delivered event for payment 1 succeeded
INSERT INTO webhook_events (id, webhook_id, event_type, payload, delivery_status, retry_count, delivered_at)
VALUES (
    'f3000000-0000-0000-0000-000000000001',
    'f2000000-0000-0000-0000-000000000001',
    'payment.succeeded',
    '{"event": "payment.succeeded", "payment_id": "e0000000-0000-0000-0000-000000000001", "amount": 59900, "currency": "SEK"}',
    'delivered',
    0,
    NOW() - INTERVAL '2 days'
);

-- Failed event (first attempt failed, retry scheduled)
INSERT INTO webhook_events (id, webhook_id, event_type, payload, delivery_status, retry_count, next_retry_at)
VALUES (
    'f3000000-0000-0000-0000-000000000002',
    'f2000000-0000-0000-0000-000000000001',
    'payment.failed',
    '{"event": "payment.failed", "payment_id": "e0000000-0000-0000-0000-000000000003", "amount": 89900, "currency": "SEK"}',
    'pending',
    1,
    NOW() + INTERVAL '5 minutes'
);

COMMIT;
