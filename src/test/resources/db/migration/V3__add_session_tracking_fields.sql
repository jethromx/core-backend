-- V3__add_session_tracking_fields.sql (H2 version)
-- Adds device tracking fields to refresh_tokens for session management

ALTER TABLE refresh_tokens
    ADD COLUMN IF NOT EXISTS device_id VARCHAR(255);

ALTER TABLE refresh_tokens
    ADD COLUMN IF NOT EXISTS user_agent VARCHAR(500);

ALTER TABLE refresh_tokens
    ADD COLUMN IF NOT EXISTS ip_address VARCHAR(45);

ALTER TABLE refresh_tokens
    ADD COLUMN IF NOT EXISTS last_used_at TIMESTAMP;

-- Update existing tokens with created_at as initial last_used_at
UPDATE refresh_tokens
SET last_used_at = created_at
WHERE last_used_at IS NULL;

-- Add index for faster lookups by user and active status
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_active ON refresh_tokens(user_id, revoked_at, expires_at);

-- Add index for device tracking
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_device ON refresh_tokens(device_id);
