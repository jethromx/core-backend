package com.mx.core.infrastructure.persistence.jpa.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mx.core.infrastructure.persistence.jpa.entity.RefreshTokenEntity;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, UUID> {
    Optional<RefreshTokenEntity> findByJti(String jti);

    @Query("SELECT COUNT(t) FROM RefreshTokenEntity t WHERE t.userId = :userId " +
           "AND t.revokedAt IS NULL AND t.expiresAt > :now")
    long countActiveTokensByUser(@Param("userId") UUID userId, @Param("now") Instant now);

    @Query("SELECT t FROM RefreshTokenEntity t WHERE t.userId = :userId " +
           "AND t.revokedAt IS NULL AND t.expiresAt > :now")
    List<RefreshTokenEntity> findActiveTokensByUser(@Param("userId") UUID userId, @Param("now") Instant now);

    List<RefreshTokenEntity> findByTokenFamily(String tokenFamily);

    @Modifying
    @Query("UPDATE RefreshTokenEntity t SET t.revokedAt = :revokedAt " +
           "WHERE t.userId = :userId AND t.revokedAt IS NULL")
    int revokeAllByUser(@Param("userId") UUID userId, @Param("revokedAt") Instant revokedAt);

    @Modifying
    @Query("UPDATE RefreshTokenEntity t SET t.revokedAt = :revokedAt " +
           "WHERE t.tokenFamily = :tokenFamily AND t.revokedAt IS NULL")
    int revokeAllByTokenFamily(@Param("tokenFamily") String tokenFamily, @Param("revokedAt") Instant revokedAt);
}