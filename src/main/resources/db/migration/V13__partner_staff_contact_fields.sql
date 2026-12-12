ALTER TABLE partner_staff
    ADD COLUMN full_name TEXT NOT NULL DEFAULT '',
    ADD COLUMN email TEXT NULL,
    ADD COLUMN phone TEXT NULL;

UPDATE partner_staff
SET full_name = username
WHERE full_name = '';

CREATE UNIQUE INDEX IF NOT EXISTS idx_partner_staff_email_unique
    ON partner_staff (email)
    WHERE email IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS idx_partner_staff_phone_unique
    ON partner_staff (phone)
    WHERE phone IS NOT NULL;
