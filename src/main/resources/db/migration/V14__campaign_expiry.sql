ALTER TABLE campaigns
    ADD COLUMN IF NOT EXISTS gift_expiry_type TEXT NULL,
    ADD COLUMN IF NOT EXISTS gift_expiry_value BIGINT NULL;
