package com.mx.core.interfaces.rest.dto.session;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO que representa una sesión activa del usuario.
 * Incluye información del dispositivo y timestamps.
 */
public record SessionResponse(
        UUID sessionId,
        String deviceId,
        String deviceName,  // Derivado del User-Agent
        String ipAddress,
        Instant createdAt,
        Instant lastUsedAt,
        Instant expiresAt,
        boolean isCurrent    // true si es la sesión actual (del token usado en la petición)
) {}
