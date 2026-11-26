CREATE TYPE auth_provider AS ENUM ('LOCAL', 'GOOGLE');

ALTER TABLE users
    ALTER COLUMN password DROP NOT NULL,
    ALTER COLUMN last_name DROP NOT NULL,
    ADD COLUMN auth_provider auth_provider NOT NULL DEFAULT 'LOCAL';