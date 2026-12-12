ALTER TABLE partners
    ADD COLUMN IF NOT EXISTS default_service_ids_json TEXT NOT NULL DEFAULT '[]';
