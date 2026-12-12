CREATE TABLE IF NOT EXISTS partners (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    status TEXT NOT NULL,
    metadata_json TEXT NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_stores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    name TEXT NOT NULL,
    status TEXT NOT NULL,
    address TEXT NULL,
    metadata_json TEXT NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_staff (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL,
    store_ids TEXT NOT NULL DEFAULT '[]',
    status TEXT NOT NULL,
    capabilities TEXT NOT NULL DEFAULT '[]',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_capabilities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_id UUID NULL REFERENCES partner_stores(id),
    flags TEXT NOT NULL,
    effective_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_point_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_id UUID NULL REFERENCES partner_stores(id),
    min_bill_amount BIGINT NOT NULL,
    step_amount BIGINT NOT NULL,
    point_per_step BIGINT NOT NULL,
    multiplier DOUBLE PRECISION NOT NULL,
    max_points_per_bill BIGINT NULL,
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_bill_receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_id UUID NOT NULL REFERENCES partner_stores(id),
    staff_id UUID NULL REFERENCES partner_staff(id),
    user_id TEXT NOT NULL,
    bill_number TEXT NOT NULL,
    bill_date TIMESTAMPTZ NOT NULL,
    amount BIGINT NOT NULL,
    state TEXT NOT NULL,
    point_transaction_id UUID NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (partner_id, store_id, bill_number)
);

CREATE TABLE IF NOT EXISTS partner_point_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_id UUID NULL REFERENCES partner_stores(id),
    staff_id UUID NULL REFERENCES partner_staff(id),
    bill_id UUID NULL REFERENCES partner_bill_receipts(id),
    bill_number TEXT NULL,
    user_id TEXT NOT NULL,
    points BIGINT NOT NULL,
    amount BIGINT NOT NULL,
    type TEXT NOT NULL,
    state TEXT NOT NULL,
    wallet_operation_id UUID NULL,
    correlation_id UUID NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_campaign_drafts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_ids TEXT NOT NULL,
    gift_template TEXT NOT NULL,
    campaign_template TEXT NOT NULL,
    notes TEXT NULL,
    state TEXT NOT NULL,
    created_by UUID NOT NULL REFERENCES partner_staff(id),
    updated_by UUID NOT NULL REFERENCES partner_staff(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_campaign_sync (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    draft_id UUID NOT NULL REFERENCES partner_campaign_drafts(id),
    partner_id UUID NOT NULL REFERENCES partners(id),
    gift_type_id UUID NULL REFERENCES gift_types(id),
    campaign_id UUID NULL REFERENCES campaigns(id),
    status TEXT NOT NULL,
    last_error TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partner_issue_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partners(id),
    store_id UUID NULL REFERENCES partner_stores(id),
    staff_id UUID NULL REFERENCES partner_staff(id),
    campaign_id UUID NOT NULL REFERENCES campaigns(id),
    user_id TEXT NOT NULL,
    bill_id UUID NULL REFERENCES partner_bill_receipts(id),
    bill_amount BIGINT NULL,
    issue_type TEXT NOT NULL,
    state TEXT NOT NULL,
    issued_gift_id UUID NULL REFERENCES issued_gifts(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_partner_staff_partner ON partner_staff(partner_id);
CREATE INDEX IF NOT EXISTS idx_partner_store_partner ON partner_stores(partner_id);
CREATE INDEX IF NOT EXISTS idx_partner_point_tx_partner ON partner_point_transactions(partner_id, store_id, state);
CREATE INDEX IF NOT EXISTS idx_partner_bill_state ON partner_bill_receipts(state);

ALTER TABLE issued_gifts
    ADD COLUMN IF NOT EXISTS staff_id UUID NULL;
ALTER TABLE issued_gifts
    ADD COLUMN IF NOT EXISTS bill_id UUID NULL;
ALTER TABLE issued_gifts
    ADD COLUMN IF NOT EXISTS bill_amount BIGINT NULL;

ALTER TABLE redemptions
    ADD COLUMN IF NOT EXISTS partner_id UUID NULL;
ALTER TABLE redemptions
    ADD COLUMN IF NOT EXISTS staff_id UUID NULL;
