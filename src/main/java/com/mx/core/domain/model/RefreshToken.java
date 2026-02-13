package com.mx.core.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Modelo de dominio para tokens de refresco (Refresh Tokens).
 * Representa una sesión de usuario con capacidades de tracking por dispositivo.
 */
public class RefreshToken {

    private final UUID id;
    private final UUID userId;
    private final String jti;
    private final String tokenFamily; // Para tracking de rotación y reuse detection
    private final Instant expiresAt;
    private final Instant createdAt;
    private final Instant revokedAt;
    
    // Session tracking fields
    private final String deviceId;    // Identificador único del dispositivo (ej: UUID del cliente)
    private final String userAgent;   // User-Agent del navegador/app
    private final String ipAddress;   // IP desde donde se creó la sesión
    private final Instant lastUsedAt; // Última vez que se usó este token

    public RefreshToken(UUID id,
                        UUID userId,
                        String jti,
                        String tokenFamily,
                        Instant expiresAt,
                        Instant createdAt,
                        Instant revokedAt,
                        String deviceId,
                        String userAgent,
                        String ipAddress,
                        Instant lastUsedAt) {
        this.id = id;
        this.userId = userId;
        this.jti = jti;
        this.tokenFamily = tokenFamily;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
        this.revokedAt = revokedAt;
        this.deviceId = deviceId;
        this.userAgent = userAgent;
        this.ipAddress = ipAddress;
        this.lastUsedAt = lastUsedAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getJti() { return jti; }
    public String getTokenFamily() { return tokenFamily; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public String getDeviceId() { return deviceId; }
    public String getUserAgent() { return userAgent; }
    public String getIpAddress() { return ipAddress; }
    public Instant getLastUsedAt() { return lastUsedAt; }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now) {
        return expiresAt.isBefore(now);
    }

    public boolean isActive(Instant now) {
        return !isRevoked() && !isExpired(now);
    }

    public RefreshToken revoke(Instant when) {
        return new RefreshToken(id, userId, jti, tokenFamily, expiresAt, createdAt, when, 
                              deviceId, userAgent, ipAddress, lastUsedAt);
    }

    /**
     * Actualiza el timestamp de último uso.
     */
    public RefreshToken updateLastUsed(Instant when) {
        return new RefreshToken(id, userId, jti, tokenFamily, expiresAt, createdAt, revokedAt,
                              deviceId, userAgent, ipAddress, when);
    }

    /**
     * Crea un nuevo refresh token en la misma familia (para rotación).
     * Se usa en token refresh para mantener el tracking de la sesión.
     */
    public RefreshToken rotate(String newJti, Instant newExpiresAt, Instant now) {
        return new RefreshToken(null, userId, newJti, tokenFamily, newExpiresAt, now, null,
                              deviceId, userAgent, ipAddress, now);
    }
}
