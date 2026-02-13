package com.mx.core.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.AuditEventRepositoryPort;
import com.mx.core.domain.model.AuditEvent;
import com.mx.core.domain.model.AuditEventType;
import com.mx.core.infrastructure.persistence.jpa.repository.AuditEventJpaRepository;
import com.mx.core.infrastructure.persistence.mapper.AuditEventPersistenceMapper;

import lombok.RequiredArgsConstructor;

/**
 * Adapter for audit event repository operations.
 */
@Component
@RequiredArgsConstructor
public class AuditEventRepositoryAdapter implements AuditEventRepositoryPort {

    private final AuditEventJpaRepository jpaRepository;
    private final AuditEventPersistenceMapper mapper;

    @Override
    public AuditEvent save(AuditEvent event) {
        var entity = mapper.toEntity(event);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<AuditEvent> findByUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaRepository.findByUserIdOrderByTimestampDesc(userId, pageable)
                .map(mapper::toDomain)
                .getContent();
    }

    @Override
    public List<AuditEvent> findByEventType(AuditEventType eventType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaRepository.findByEventTypeOrderByTimestampDesc(eventType, pageable)
                .map(mapper::toDomain)
                .getContent();
    }

    @Override
    public List<AuditEvent> findFailedEvents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaRepository.findBySuccessFalseOrderByTimestampDesc(pageable)
                .map(mapper::toDomain)
                .getContent();
    }

    @Override
    public List<AuditEvent> findByTimestampBetween(Instant start, Instant end, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaRepository.findByTimestampBetween(start, end, pageable)
                .map(mapper::toDomain)
                .getContent();
    }

    @Override
    public List<AuditEvent> findByUserIdAndTimestampBetween(UUID userId, Instant start, Instant end) {
        return jpaRepository.findByUserIdAndTimestampBetween(userId, start, end)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countFailedLoginAttempts(String username, int minutes) {
        Instant since = Instant.now().minusSeconds(minutes * 60L);
        return jpaRepository.countFailedLoginAttempts(username, since);
    }
}
