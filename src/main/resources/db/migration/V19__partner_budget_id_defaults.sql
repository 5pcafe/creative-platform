ALTER TABLE partner_budgets
    ALTER COLUMN id SET DEFAULT gen_random_uuid();

ALTER TABLE partner_budget_transactions
    ALTER COLUMN id SET DEFAULT gen_random_uuid();

ALTER TABLE budget_allocations
    ALTER COLUMN id SET DEFAULT gen_random_uuid();

ALTER TABLE partner_budget_requests
    ALTER COLUMN id SET DEFAULT gen_random_uuid();
