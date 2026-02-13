package com.mx.core.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mx.core.domain.model.RefreshToken;

public interface RefreshTokenRepositoryPort {

    Optional<RefreshToken> findByJti(String jti);

    Optional<RefreshToken> findById(UUID id);

    RefreshToken save(RefreshToken token);

    /**
     * Cuenta tokens activos (no revocados, no expirados) para un usuario.
     */
    long countActiveTokensByUser(UUID userId, Instant now);

    /**
     * Obtiene todos los tokens activos de un usuario.
     */
    List<RefreshToken> findActiveTokensByUser(UUID userId, Instant now);

    /**
     * Obtiene todos los tokens de una familia (para reuse detection).
     */
    List<RefreshToken> findByTokenFamily(String tokenFamily);

    /**
     * Revoca todos los tokens activos de un usuario (logout all).
     */
    int revokeAllByUser(UUID userId, Instant revokedAt);

    /**
     * Revoca todos los tokens de una familia (reuse detection).
     */
    int revokeAllByTokenFamily(String tokenFamily, Instant revokedAt);
}
