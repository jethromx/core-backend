package com.mx.core.interfaces.rest.controller;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.service.audit.AuditService;
import com.mx.core.domain.model.AuditEvent;
import com.mx.core.domain.model.AuditEventType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for audit event queries.
 * Provides endpoints to view audit history for compliance and security monitoring.
 */
@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
@Tag(name = "Audit", description = "Audit trail and compliance monitoring")
@SecurityRequirement(name = "bearer-jwt")
public class AuditController {

    private final AuditService auditService;

    @Operation(
        summary = "Get audit events for current user",
        description = "Retrieves audit history for the authenticated user. Returns up to 100 most recent events."
    )
    @GetMapping("/me")
    public ResponseEntity<List<AuditEventResponse>> getMyAuditHistory(
            @AuthenticationPrincipal String userId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "50") int size) {
        
        size = Math.min(size, 100); // Limit max page size
        UUID userUuid = UUID.fromString(userId);
        
        List<AuditEvent> events = auditService.getUserAuditHistory(userUuid, page, size);
        List<AuditEventResponse> response = events.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get audit events by type",
        description = "Retrieves audit events filtered by type. Requires ADMIN role."
    )
    @GetMapping("/events")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuditEventResponse>> getEventsByType(
            @Parameter(description = "Event type to filter by") @RequestParam AuditEventType eventType,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "50") int size) {
        
        size = Math.min(size, 100);
        List<AuditEvent> events = auditService.getEventsByType(eventType, page, size);
        List<AuditEventResponse> response = events.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get failed security events",
        description = "Retrieves failed authentication and authorization events for security monitoring. Requires ADMIN role."
    )
    @GetMapping("/failed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuditEventResponse>> getFailedEvents(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "50") int size) {
        
        size = Math.min(size, 100);
        List<AuditEvent> events = auditService.getFailedEvents(page, size);
        List<AuditEventResponse> response = events.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get recent audit events",
        description = "Retrieves audit events from the last N hours. Requires ADMIN role."
    )
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuditEventResponse>> getRecentEvents(
            @Parameter(description = "Hours to look back (default 24)") @RequestParam(defaultValue = "24") int hours,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "50") int size) {
        
        size = Math.min(size, 100);
        Instant end = Instant.now();
        Instant start = end.minus(hours, ChronoUnit.HOURS);
        
        List<AuditEvent> events = auditService.getEventsBetween(start, end, page, size);
        List<AuditEventResponse> response = events.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    private AuditEventResponse toResponse(AuditEvent event) {
        return new AuditEventResponse(
                event.getId(),
                event.getEventType(),
                event.getUserId(),
                event.getUsername(),
                event.getIpAddress(),
                event.getUserAgent(),
                event.getDetails(),
                event.getTimestamp(),
                event.isSuccess()
        );
    }

    /**
     * DTO for audit event response.
     */
    public record AuditEventResponse(
            UUID id,
            AuditEventType eventType,
            UUID userId,
            String username,
            String ipAddress,
            String userAgent,
            String details,
            Instant timestamp,
            boolean success
    ) {}
}
