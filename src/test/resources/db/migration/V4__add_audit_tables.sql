-- Migration V4: Add audit tables and audit fields to existing entities (H2 Test Version)

-- =====================================================
-- 1. Create audit_events table
-- =====================================================
CREATE TABLE IF NOT EXISTS audit_events (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    event_type VARCHAR(50) NOT NULL,
    user_id UUID,
    username VARCHAR(255),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    details VARCHAR(1000),
    metadata VARCHAR(5000), -- H2 doesn't have JSONB, use VARCHAR
    timestamp TIMESTAMP NOT NULL,
    success BOOLEAN NOT NULL DEFAULT TRUE,
    
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for efficient querying
CREATE INDEX IF NOT EXISTS idx_audit_user_id ON audit_events(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_event_type ON audit_events(event_type);
CREATE INDEX IF NOT EXISTS idx_audit_timestamp ON audit_events(timestamp);
CREATE INDEX IF NOT EXISTS idx_audit_success ON audit_events(success);
CREATE INDEX IF NOT EXISTS idx_audit_username ON audit_events(username);

-- =====================================================
-- 2. Add audit fields to users table
-- =====================================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS created_by UUID;
ALTER TABLE users ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS updated_by UUID;
ALTER TABLE users ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

-- =====================================================
-- 3. Add audit fields to roles table
-- =====================================================
ALTER TABLE roles ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT NOW();
ALTER TABLE roles ADD COLUMN IF NOT EXISTS created_by UUID;
ALTER TABLE roles ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE roles ADD COLUMN IF NOT EXISTS updated_by UUID;
ALTER TABLE roles ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

-- =====================================================
-- 4. Add audit fields to refresh_tokens table
-- =====================================================
ALTER TABLE refresh_tokens ADD COLUMN IF NOT EXISTS created_by UUID;
ALTER TABLE refresh_tokens ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE refresh_tokens ADD COLUMN IF NOT EXISTS updated_by UUID;
