package com.mx.core.infrastructure.persistence.jpa.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mx.core.domain.model.AuditEventType;
import com.mx.core.infrastructure.persistence.jpa.entity.AuditEventEntity;

/**
 * JPA repository for audit events.
 */
public interface AuditEventJpaRepository extends JpaRepository<AuditEventEntity, UUID> {

    /**
     * Find all audit events for a specific user.
     */
    Page<AuditEventEntity> findByUserIdOrderByTimestampDesc(UUID userId, Pageable pageable);

    /**
     * Find audit events by type.
     */
    Page<AuditEventEntity> findByEventTypeOrderByTimestampDesc(AuditEventType eventType, Pageable pageable);

    /**
     * Find failed events (security monitoring).
     */
    Page<AuditEventEntity> findBySuccessFalseOrderByTimestampDesc(Pageable pageable);

    /**
     * Find events within a time range.
     */
    @Query("SELECT e FROM AuditEventEntity e WHERE e.timestamp BETWEEN :start AND :end ORDER BY e.timestamp DESC")
    Page<AuditEventEntity> findByTimestampBetween(
            @Param("start") Instant start,
            @Param("end") Instant end,
            Pageable pageable
    );

    /**
     * Find events for a user within a time range.
     */
    @Query("SELECT e FROM AuditEventEntity e WHERE e.userId = :userId AND e.timestamp BETWEEN :start AND :end ORDER BY e.timestamp DESC")
    List<AuditEventEntity> findByUserIdAndTimestampBetween(
            @Param("userId") UUID userId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    /**
     * Count failed login attempts for a username in the last N minutes.
     */
    @Query("SELECT COUNT(e) FROM AuditEventEntity e WHERE e.username = :username AND e.eventType = 'LOGIN_FAILED' AND e.timestamp > :since")
    long countFailedLoginAttempts(@Param("username") String username, @Param("since") Instant since);
}
