package com.mx.core.application.service.audit;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.out.AuditEventRepositoryPort;
import com.mx.core.domain.model.AuditEvent;
import com.mx.core.domain.model.AuditEventType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for audit event management.
 * Handles logging and querying of audit events for compliance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditEventRepositoryPort auditEventRepository;

    /**
     * Log an audit event.
     * Uses REQUIRES_NEW to ensure event is saved even if parent transaction rolls back.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEvent(AuditEvent event) {
        try {
            auditEventRepository.save(event);
            log.debug("Audit event logged: {} - {}", event.getEventType(), event.getDetails());
        } catch (Exception e) {
            // Never fail the main operation due to audit logging failure
            log.error("Failed to log audit event: {}", event.getEventType(), e);
        }
    }

    /**
     * Log login success.
     */
    public void logLoginSuccess(UUID userId, String username, String ipAddress, String userAgent) {
        logEvent(AuditEvent.loginSuccess(userId, username, ipAddress, userAgent));
    }

    /**
     * Log login failure.
     */
    public void logLoginFailed(String username, String ipAddress, String userAgent, String reason) {
        logEvent(AuditEvent.loginFailed(username, ipAddress, userAgent, reason));
    }

    /**
     * Log logout.
     */
    public void logLogout(UUID userId, String username, String ipAddress) {
        logEvent(AuditEvent.logout(userId, username, ipAddress));
    }

    /**
     * Log token reuse detection (security event).
     */
    public void logTokenReuseDetected(UUID userId, String jti, String tokenFamily, String ipAddress) {
        logEvent(AuditEvent.tokenReuseDetected(userId, jti, tokenFamily, ipAddress));
    }

    /**
     * Get audit events for a user.
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getUserAuditHistory(UUID userId, int page, int size) {
        return auditEventRepository.findByUserId(userId, page, size);
    }

    /**
     * Get audit events by type.
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getEventsByType(AuditEventType eventType, int page, int size) {
        return auditEventRepository.findByEventType(eventType, page, size);
    }

    /**
     * Get failed events (security monitoring).
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getFailedEvents(int page, int size) {
        return auditEventRepository.findFailedEvents(page, size);
    }

    /**
     * Get events within a time range.
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getEventsBetween(Instant start, Instant end, int page, int size) {
        return auditEventRepository.findByTimestampBetween(start, end, page, size);
    }

    /**
     * Check if a user has exceeded failed login attempts.
     */
    @Transactional(readOnly = true)
    public boolean hasExceededFailedLoginAttempts(String username, int maxAttempts, int timeWindowMinutes) {
        long failedAttempts = auditEventRepository.countFailedLoginAttempts(username, timeWindowMinutes);
        return failedAttempts >= maxAttempts;
    }
}
