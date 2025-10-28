CREATE TABLE IF NOT EXISTS gift_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    description TEXT NULL,
    image_url TEXT NULL,
    code TEXT NOT NULL UNIQUE,
    kind TEXT NOT NULL,
    condition_json TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gift_type_id UUID NOT NULL REFERENCES gift_types(id),
    name TEXT NOT NULL,
    source TEXT NOT NULL,
    start_at TIMESTAMPTZ NULL,
    end_at TIMESTAMPTZ NULL,
    per_user_limit INT NULL,
    status TEXT NOT NULL,
    total_stock BIGINT NULL,
    price BIGINT NOT NULL DEFAULT 0,
    total_claimed BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS issued_gifts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL,
    campaign_id UUID NOT NULL REFERENCES campaigns(id),
    gift_type_id UUID NOT NULL REFERENCES gift_types(id),
    code TEXT NULL,
    state TEXT NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL,
    activated_at TIMESTAMPTZ NULL,
    redeemed_at TIMESTAMPTZ NULL,
    expires_at TIMESTAMPTZ NULL,
    partner_id UUID NULL,
    store_id UUID NULL,
    condition_json TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS redemptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issued_gift_id UUID NOT NULL REFERENCES issued_gifts(id),
    store_id UUID NULL,
    amount NUMERIC NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_gift_types_code ON gift_types(code);
CREATE INDEX IF NOT EXISTS idx_campaigns_status ON campaigns(status);
CREATE INDEX IF NOT EXISTS idx_campaigns_gift_type ON campaigns(gift_type_id);
CREATE INDEX IF NOT EXISTS idx_issued_user_state ON issued_gifts(user_id, state);
CREATE INDEX IF NOT EXISTS idx_issued_campaign_user ON issued_gifts(campaign_id, user_id);
CREATE INDEX IF NOT EXISTS idx_issued_expires ON issued_gifts(expires_at, state);
CREATE INDEX IF NOT EXISTS idx_redemptions_issued ON redemptions(issued_gift_id);
