package com.mx.core.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Domain model for audit events.
 * Represents security and compliance tracking events.
 */
public class AuditEvent {

    private final UUID id;
    private final AuditEventType eventType;
    private final UUID userId;
    private final String username;
    private final String ipAddress;
    private final String userAgent;
    private final String details;
    private final Map<String, Object> metadata;
    private final Instant timestamp;
    private final boolean success;

    public AuditEvent(
            UUID id,
            AuditEventType eventType,
            UUID userId,
            String username,
            String ipAddress,
            String userAgent,
            String details,
            Map<String, Object> metadata,
            Instant timestamp,
            boolean success) {
        this.id = id;
        this.eventType = eventType;
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.details = details;
        this.metadata = metadata;
        this.timestamp = timestamp;
        this.success = success;
    }

    // Static factory methods for common events
    public static AuditEvent loginSuccess(UUID userId, String username, String ipAddress, String userAgent) {
        return new AuditEvent(
                null,
                AuditEventType.LOGIN_SUCCESS,
                userId,
                username,
                ipAddress,
                userAgent,
                "User logged in successfully",
                null,
                Instant.now(),
                true
        );
    }

    public static AuditEvent loginFailed(String username, String ipAddress, String userAgent, String reason) {
        return new AuditEvent(
                null,
                AuditEventType.LOGIN_FAILED,
                null,
                username,
                ipAddress,
                userAgent,
                "Login failed: " + reason,
                null,
                Instant.now(),
                false
        );
    }

    public static AuditEvent logout(UUID userId, String username, String ipAddress) {
        return new AuditEvent(
                null,
                AuditEventType.LOGOUT,
                userId,
                username,
                ipAddress,
                null,
                "User logged out",
                null,
                Instant.now(),
                true
        );
    }

    public static AuditEvent tokenReuseDetected(UUID userId, String jti, String tokenFamily, String ipAddress) {
        return new AuditEvent(
                null,
                AuditEventType.TOKEN_REUSE_DETECTED,
                userId,
                null,
                ipAddress,
                null,
                String.format("Token reuse detected - JTI: %s, Family: %s", jti, tokenFamily),
                Map.of("jti", jti, "tokenFamily", tokenFamily),
                Instant.now(),
                false
        );
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public AuditEventType getEventType() {
        return eventType;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public String getDetails() {
        return details;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public boolean isSuccess() {
        return success;
    }
}
