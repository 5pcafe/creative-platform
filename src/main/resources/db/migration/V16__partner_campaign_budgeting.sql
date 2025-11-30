CREATE TABLE IF NOT EXISTS partner_budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL,
    name TEXT NOT NULL,
    currency VARCHAR(16) NOT NULL,
    conversion_rate_to_platform_unit NUMERIC(24, 8) NOT NULL,
    total_amount BIGINT NOT NULL DEFAULT 0,
    reserved_amount BIGINT NOT NULL DEFAULT 0,
    used_amount BIGINT NOT NULL DEFAULT 0,
    tags_json TEXT NOT NULL DEFAULT '[]',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS partner_budget_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL,
    budget_id UUID NOT NULL REFERENCES partner_budgets (id),
    allocation_id UUID NULL,
    campaign_id UUID NULL,
    budget_request_id UUID NULL,
    reason TEXT NULL,
    type VARCHAR(32) NOT NULL,
    amount BIGINT NOT NULL,
    currency VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_partner_budget_tx_budget ON partner_budget_transactions (budget_id);
CREATE INDEX IF NOT EXISTS idx_partner_budget_tx_partner ON partner_budget_transactions (partner_id);

CREATE TABLE IF NOT EXISTS budget_allocations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL,
    budget_id UUID NOT NULL REFERENCES partner_budgets (id),
    campaign_draft_id UUID NOT NULL,
    campaign_id UUID NULL,
    allocated_amount BIGINT NOT NULL,
    consumed_amount BIGINT NOT NULL DEFAULT 0,
    budget_currency VARCHAR(16) NOT NULL,
    conversion_rate_to_platform_unit NUMERIC(24, 8) NOT NULL,
    platform_total BIGINT NOT NULL,
    unit_price BIGINT NOT NULL,
    total_stock BIGINT NOT NULL,
    state VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_budget_allocations_budget ON budget_allocations (budget_id);
CREATE INDEX IF NOT EXISTS idx_budget_allocations_partner ON budget_allocations (partner_id);
CREATE INDEX IF NOT EXISTS idx_budget_allocations_state ON budget_allocations (state);

CREATE TABLE IF NOT EXISTS partner_budget_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL,
    budget_id UUID NULL REFERENCES partner_budgets (id),
    budget_name TEXT NULL,
    requested_amount BIGINT NOT NULL,
    currency VARCHAR(16) NOT NULL,
    purpose TEXT,
    rejection_reason TEXT NULL,
    state VARCHAR(32) NOT NULL,
    reviewer_id UUID NULL,
    reviewed_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE partner_campaign_drafts
    ADD COLUMN IF NOT EXISTS funding_mode VARCHAR(32) NOT NULL DEFAULT 'PLATFORM_POINTS',
    ADD COLUMN IF NOT EXISTS budget_id UUID NULL,
    ADD COLUMN IF NOT EXISTS budget_allocation_id UUID NULL,
    ADD COLUMN IF NOT EXISTS budget_amount BIGINT NULL;

ALTER TABLE partner_campaign_sync
    ADD COLUMN IF NOT EXISTS funding_mode VARCHAR(32) NOT NULL DEFAULT 'PLATFORM_POINTS',
    ADD COLUMN IF NOT EXISTS budget_allocation_id UUID NULL,
    ADD COLUMN IF NOT EXISTS settled_at TIMESTAMPTZ NULL;

ALTER TABLE campaigns
    ADD COLUMN IF NOT EXISTS partner_id UUID NULL;
