-- V2__add_token_family_column.sql
-- Adds token_family column to support refresh token rotation and reuse detection

ALTER TABLE refresh_tokens
    ADD COLUMN token_family VARCHAR(120);

-- Populate existing rows with their JTI as token_family (each existing token is its own family)
UPDATE refresh_tokens
SET token_family = jti
WHERE token_family IS NULL;

-- Now make the column NOT NULL
ALTER TABLE refresh_tokens
    ALTER COLUMN token_family SET NOT NULL;

-- Add index for better query performance on token family lookups
CREATE INDEX idx_refresh_tokens_token_family ON refresh_tokens(token_family);
