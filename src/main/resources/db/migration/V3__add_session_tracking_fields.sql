-- V3__add_session_tracking_fields.sql
-- Adds device tracking fields to refresh_tokens for session management

ALTER TABLE refresh_tokens
    ADD COLUMN device_id VARCHAR(255),
    ADD COLUMN user_agent VARCHAR(500),
    ADD COLUMN ip_address VARCHAR(45),
    ADD COLUMN last_used_at TIMESTAMP;

-- Update existing tokens with created_at as initial last_used_at
UPDATE refresh_tokens
SET last_used_at = created_at
WHERE last_used_at IS NULL;

-- Add index for faster lookups by user and active status
CREATE INDEX idx_refresh_tokens_user_active ON refresh_tokens(user_id, revoked_at, expires_at)
WHERE revoked_at IS NULL;

-- Add index for device tracking
CREATE INDEX idx_refresh_tokens_device ON refresh_tokens(device_id)
WHERE device_id IS NOT NULL;

COMMENT ON COLUMN refresh_tokens.device_id IS 'Unique device identifier (client-generated UUID)';
COMMENT ON COLUMN refresh_tokens.user_agent IS 'Browser/app user agent string';
COMMENT ON COLUMN refresh_tokens.ip_address IS 'IP address from which session was created';
COMMENT ON COLUMN refresh_tokens.last_used_at IS 'Last time this token was used for refresh';
