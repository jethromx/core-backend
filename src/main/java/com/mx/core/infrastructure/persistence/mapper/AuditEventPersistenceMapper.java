package com.mx.core.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mx.core.domain.model.AuditEvent;
import com.mx.core.infrastructure.persistence.jpa.entity.AuditEventEntity;

/**
 * Mapper between AuditEvent domain model and AuditEventEntity JPA entity.
 */
@Component
public class AuditEventPersistenceMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuditEventEntity toEntity(AuditEvent domain) {
        var entity = new AuditEventEntity();
        entity.setId(domain.getId());
        entity.setEventType(domain.getEventType());
        entity.setUserId(domain.getUserId());
        entity.setUsername(domain.getUsername());
        entity.setIpAddress(domain.getIpAddress());
        entity.setUserAgent(domain.getUserAgent());
        entity.setDetails(domain.getDetails());
        entity.setTimestamp(domain.getTimestamp());
        entity.setSuccess(domain.isSuccess());

        // Serialize metadata to JSON
        if (domain.getMetadata() != null && !domain.getMetadata().isEmpty()) {
            try {
                entity.setMetadata(objectMapper.writeValueAsString(domain.getMetadata()));
            } catch (JsonProcessingException e) {
                entity.setMetadata("{}");
            }
        }

        return entity;
    }

    public AuditEvent toDomain(AuditEventEntity entity) {
        return new AuditEvent(
                entity.getId(),
                entity.getEventType(),
                entity.getUserId(),
                entity.getUsername(),
                entity.getIpAddress(),
                entity.getUserAgent(),
                entity.getDetails(),
                null, // metadata deserialization could be added if needed
                entity.getTimestamp(),
                entity.isSuccess()
        );
    }
}
