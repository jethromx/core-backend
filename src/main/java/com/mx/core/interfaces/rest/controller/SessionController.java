package com.mx.core.interfaces.rest.controller;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.port.in.AuthUseCase;
import com.mx.core.domain.model.RefreshToken;
import com.mx.core.interfaces.rest.dto.session.SessionResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/sessions")
@Tag(name = "Sessions", description = "Gestión de sesiones activas del usuario")
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    private static final Logger log = LoggerFactory.getLogger(SessionController.class);
    private final AuthUseCase authUseCase;

    public SessionController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar sesiones activas", 
               description = "Obtiene todas las sesiones activas del usuario autenticado")
    public ResponseEntity<List<SessionResponse>> getActiveSessions(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        log.info("GET /api/v1/sessions - User: {}", userId);
        
        List<RefreshToken> sessions = authUseCase.getActiveSessions(userId);
        
        List<SessionResponse> response = sessions.stream()
                .map(this::toSessionResponse)
                .collect(Collectors.toList());
        
        log.debug("Returning {} active sessions for user: {}", response.size(), userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{sessionId}")
    @Operation(summary = "Cerrar sesión específica",
               description = "Revoca una sesión activa por su ID")
    public ResponseEntity<Void> revokeSession(
            @PathVariable UUID sessionId,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        log.info("DELETE /api/v1/sessions/{} - User: {}", sessionId, userId);
        
        authUseCase.revokeSession(userId, sessionId);
        
        log.debug("Session {} revoked for user: {}", sessionId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Cerrar todas las sesiones",
               description = "Revoca todas las sesiones activas del usuario (logout all)")
    public ResponseEntity<Void> revokeAllSessions(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        log.info("DELETE /api/v1/sessions - User: {}", userId);
        
        authUseCase.logoutAll(userId);
        
        log.debug("All sessions revoked for user: {}", userId);
        return ResponseEntity.noContent().build();
    }

    private SessionResponse toSessionResponse(RefreshToken token) {
        String deviceName = extractDeviceName(token.getUserAgent());
        Instant lastUsed = token.getLastUsedAt() != null ? token.getLastUsedAt() : token.getCreatedAt();
        
        return new SessionResponse(
                token.getId(),
                token.getDeviceId(),
                deviceName,
                token.getIpAddress(),
                token.getCreatedAt(),
                lastUsed,
                token.getExpiresAt(),
                false // isCurrent se puede calcular comparando con el JTI del token actual
        );
    }

    private String extractDeviceName(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return "Dispositivo desconocido";
        }
        
        // Detección simple de dispositivos comunes
        if (userAgent.contains("iPhone")) return "iPhone";
        if (userAgent.contains("iPad")) return "iPad";
        if (userAgent.contains("Android")) return "Android";
        if (userAgent.contains("Windows")) return "Windows PC";
        if (userAgent.contains("Macintosh")) return "Mac";
        if (userAgent.contains("Linux")) return "Linux";
        if (userAgent.contains("Chrome")) return "Chrome Browser";
        if (userAgent.contains("Firefox")) return "Firefox Browser";
        if (userAgent.contains("Safari")) return "Safari Browser";
        
        // Truncate for display if too long
        return userAgent.length() > 50 ? userAgent.substring(0, 47) + "..." : userAgent;
    }
}
