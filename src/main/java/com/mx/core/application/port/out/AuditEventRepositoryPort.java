package com.mx.core.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.mx.core.domain.model.AuditEvent;
import com.mx.core.domain.model.AuditEventType;

/**
 * Port for audit event repository operations.
 */
public interface AuditEventRepositoryPort {

    /**
     * Save an audit event.
     */
    AuditEvent save(AuditEvent event);

    /**
     * Find audit events for a specific user.
     */
    List<AuditEvent> findByUserId(UUID userId, int page, int size);

    /**
     * Find audit events by type.
     */
    List<AuditEvent> findByEventType(AuditEventType eventType, int page, int size);

    /**
     * Find failed events (for security monitoring).
     */
    List<AuditEvent> findFailedEvents(int page, int size);

    /**
     * Find events within a time range.
     */
    List<AuditEvent> findByTimestampBetween(Instant start, Instant end, int page, int size);

    /**
     * Find events for a user within a time range.
     */
    List<AuditEvent> findByUserIdAndTimestampBetween(UUID userId, Instant start, Instant end);

    /**
     * Count failed login attempts for a username in the last N minutes.
     */
    long countFailedLoginAttempts(String username, int minutes);
}
