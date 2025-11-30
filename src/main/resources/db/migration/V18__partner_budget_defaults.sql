ALTER TABLE partner_budgets
    ALTER COLUMN currency SET DEFAULT 'VND',
    ALTER COLUMN conversion_rate_to_platform_unit SET DEFAULT 0.001;
