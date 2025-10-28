CREATE TABLE IF NOT EXISTS shop_blocks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT NULL,
    priority INT NOT NULL,
    status TEXT NOT NULL,
    filter_condition TEXT NOT NULL,
    campaign_ids_json TEXT NOT NULL DEFAULT '[]',
    service_ids_json TEXT NOT NULL DEFAULT '[]',
    start_at TIMESTAMPTZ NULL,
    end_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_shop_blocks_priority ON shop_blocks(priority);
