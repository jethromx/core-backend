-- Migration V4: Add audit tables and audit fields to existing entities

-- =====================================================
-- 1. Create audit_events table
-- =====================================================
CREATE TABLE audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(50) NOT NULL,
    user_id UUID,
    username VARCHAR(255),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    details VARCHAR(1000),
    metadata JSONB,
    timestamp TIMESTAMP NOT NULL,
    success BOOLEAN NOT NULL DEFAULT true,
    
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for efficient querying
CREATE INDEX idx_audit_user_id ON audit_events(user_id);
CREATE INDEX idx_audit_event_type ON audit_events(event_type);
CREATE INDEX idx_audit_timestamp ON audit_events(timestamp);
CREATE INDEX idx_audit_success ON audit_events(success);
CREATE INDEX idx_audit_username ON audit_events(username);

-- Index for failed login tracking
CREATE INDEX idx_audit_failed_login ON audit_events(username, event_type, timestamp) 
    WHERE event_type = 'LOGIN_FAILED';

COMMENT ON TABLE audit_events IS 'Audit log for compliance and security tracking';
COMMENT ON COLUMN audit_events.event_type IS 'Type of event (LOGIN_SUCCESS, USER_CREATED, etc.)';
COMMENT ON COLUMN audit_events.metadata IS 'Additional event metadata in JSON format';

-- =====================================================
-- 2. Add audit fields to users table
-- =====================================================
ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS created_by UUID,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_by UUID,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

-- Set created_at as created date for existing records if not set
UPDATE users SET created_at = NOW() WHERE created_at IS NULL;

-- Create index for soft delete queries
CREATE INDEX idx_users_deleted_at ON users(deleted_at) WHERE deleted_at IS NULL;

COMMENT ON COLUMN users.created_by IS 'User ID who created this user';
COMMENT ON COLUMN users.updated_at IS 'Timestamp of last update';
COMMENT ON COLUMN users.updated_by IS 'User ID who last updated this user';
COMMENT ON COLUMN users.deleted_at IS 'Soft delete timestamp';

-- =====================================================
-- 3. Add audit fields to roles table
-- =====================================================
ALTER TABLE roles 
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT NOW(),
    ADD COLUMN IF NOT EXISTS created_by UUID,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_by UUID,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

CREATE INDEX idx_roles_deleted_at ON roles(deleted_at) WHERE deleted_at IS NULL;

COMMENT ON COLUMN roles.created_at IS 'Timestamp when role was created';
COMMENT ON COLUMN roles.created_by IS 'User ID who created this role';
COMMENT ON COLUMN roles.updated_at IS 'Timestamp of last update';
COMMENT ON COLUMN roles.updated_by IS 'User ID who last updated this role';
COMMENT ON COLUMN roles.deleted_at IS 'Soft delete timestamp';

-- =====================================================
-- 4. Add audit fields to refresh_tokens table
-- =====================================================
ALTER TABLE refresh_tokens 
    ADD COLUMN IF NOT EXISTS created_by UUID,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_by UUID;

-- Note: refresh_tokens already has created_at and revoked_at serves as deletion marker

COMMENT ON COLUMN refresh_tokens.created_by IS 'User ID who created this token (usually the user themselves)';
COMMENT ON COLUMN refresh_tokens.updated_at IS 'Timestamp of last update';
COMMENT ON COLUMN refresh_tokens.updated_by IS 'User ID who last updated this token';
