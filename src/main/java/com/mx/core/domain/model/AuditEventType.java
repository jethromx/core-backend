package com.mx.core.domain.model;

/**
 * Types of audit events for compliance and security tracking.
 */
public enum AuditEventType {
    
    // Authentication Events
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    LOGOUT_ALL,
    TOKEN_REFRESH,
    TOKEN_REVOKED,
    SESSION_EXPIRED,
    
    // User Management Events
    USER_CREATED,
    USER_UPDATED,
    USER_DELETED,
    USER_ENABLED,
    USER_DISABLED,
    PASSWORD_CHANGED,
    
    // Role & Permission Events
    ROLE_CREATED,
    ROLE_UPDATED,
    ROLE_DELETED,
    ROLE_ASSIGNED,
    ROLE_REMOVED,
    PERMISSIONS_UPDATED,
    
    // Security Events
    UNAUTHORIZED_ACCESS_ATTEMPT,
    RATE_LIMIT_EXCEEDED,
    SUSPICIOUS_ACTIVITY,
    TOKEN_REUSE_DETECTED,
    
    // System Events
    CONFIGURATION_CHANGED,
    DATA_EXPORTED,
    DATA_IMPORTED,
    BACKUP_CREATED,
    BACKUP_RESTORED
}
