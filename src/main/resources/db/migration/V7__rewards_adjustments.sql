-- Drop uniqueness constraint and index on gift_types.code to allow duplicate codes
ALTER TABLE gift_types
    DROP CONSTRAINT IF EXISTS gift_types_code_key;

DROP INDEX IF EXISTS idx_gift_types_code;

-- Add reference name column to gift_types
ALTER TABLE gift_types
    ADD COLUMN IF NOT EXISTS ref_name TEXT NULL;

-- Populate ref_name from existing condition snapshot when available
UPDATE gift_types
SET ref_name = COALESCE(ref_name, NULLIF(condition_json, '')::jsonb ->> 'refName')
WHERE ref_name IS NULL;

-- Extend issued_gifts with gift metadata snapshots
ALTER TABLE issued_gifts
    ADD COLUMN IF NOT EXISTS gift_name TEXT NULL,
    ADD COLUMN IF NOT EXISTS gift_description TEXT NULL,
    ADD COLUMN IF NOT EXISTS gift_ref_id TEXT NULL,
    ADD COLUMN IF NOT EXISTS gift_ref_name TEXT NULL;

-- Backfill existing issued gift metadata from current gift types / condition snapshot
UPDATE issued_gifts ig
SET gift_name = COALESCE(ig.gift_name, gt.name),
    gift_description = COALESCE(ig.gift_description, gt.description),
    gift_ref_name = COALESCE(
        ig.gift_ref_name,
        gt.ref_name,
        NULLIF(ig.condition_json, '')::jsonb ->> 'refName'
    ),
    gift_ref_id = COALESCE(
        ig.gift_ref_id,
        NULLIF(ig.condition_json, '')::jsonb ->> 'refId'
    )
FROM gift_types gt
WHERE ig.gift_type_id = gt.id;

-- Ensure updated_at timestamps keep reflecting latest change
ALTER TABLE gift_types
    ALTER COLUMN updated_at SET DEFAULT now();

ALTER TABLE issued_gifts
    ALTER COLUMN updated_at SET DEFAULT now();
