ALTER TABLE gift_types
    ADD COLUMN IF NOT EXISTS discount_max_amount BIGINT NULL,
    ADD COLUMN IF NOT EXISTS discount_percent INT NULL,
    ADD COLUMN IF NOT EXISTS min_bill_amount BIGINT NULL,
    ADD COLUMN IF NOT EXISTS user_guide TEXT NULL;

UPDATE gift_types
SET kind = 'DISCOUNT'
WHERE kind IN ('PERCENT_OFF', 'AMOUNT_OFF');
