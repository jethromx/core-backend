package com.mx.core.domain.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {

    @Test
    void shouldNotBeRevokedWhenRevokedAtIsNull() {
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            Instant.now().plus(1, ChronoUnit.DAYS),
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        assertThat(token.isRevoked()).isFalse();
    }

    @Test
    void shouldBeRevokedWhenRevokedAtIsSet() {
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            Instant.now().plus(1, ChronoUnit.DAYS),
            Instant.now(),
            Instant.now(),
            null, null, null, Instant.now()
        );

        assertThat(token.isRevoked()).isTrue();
    }

    @Test
    void shouldBeExpiredWhenExpiresAtIsInThePast() {
        Instant past = Instant.now().minus(1, ChronoUnit.DAYS);
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            past,
            Instant.now().minus(2, ChronoUnit.DAYS),
            null,
            null, null, null, Instant.now()
        );

        assertThat(token.isExpired(Instant.now())).isTrue();
    }

    @Test
    void shouldNotBeExpiredWhenExpiresAtIsInTheFuture() {
        Instant future = Instant.now().plus(1, ChronoUnit.DAYS);
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            future,
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        assertThat(token.isExpired(Instant.now())).isFalse();
    }

    @Test
    void shouldBeActiveWhenNotRevokedAndNotExpired() {
        Instant future = Instant.now().plus(1, ChronoUnit.DAYS);
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            future,
            Instant.now(),
            null,
            null, null, null, Instant.now()
        );

        assertThat(token.isActive(Instant.now())).isTrue();
    }

    @Test
    void shouldNotBeActiveWhenRevoked() {
        Instant future = Instant.now().plus(1, ChronoUnit.DAYS);
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            future,
            Instant.now(),
            Instant.now(),
            null, null, null, Instant.now()
        );

        assertThat(token.isActive(Instant.now())).isFalse();
    }

    @Test
    void shouldNotBeActiveWhenExpired() {
        Instant past = Instant.now().minus(1, ChronoUnit.DAYS);
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            past,
            Instant.now().minus(2, ChronoUnit.DAYS),
            null,
            null, null, null, Instant.now()
        );

        assertThat(token.isActive(Instant.now())).isFalse();
    }

    @Test
    void shouldRevokeToken() {
        Instant now = Instant.now();
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "test-jti",
            "test-family",
            now.plus(1, ChronoUnit.DAYS),
            now,
            null,
            null, null, null, Instant.now()
        );

        RefreshToken revoked = token.revoke(now);

        assertThat(revoked.isRevoked()).isTrue();
        assertThat(revoked.getRevokedAt()).isEqualTo(now);
        assertThat(revoked.getId()).isEqualTo(token.getId());
        assertThat(revoked.getUserId()).isEqualTo(token.getUserId());
        assertThat(revoked.getJti()).isEqualTo(token.getJti());
        assertThat(revoked.getTokenFamily()).isEqualTo(token.getTokenFamily());
    }

    @Test
    void shouldRotateToken() {
        Instant now = Instant.now();
        Instant newExpiry = now.plus(30, ChronoUnit.DAYS);
        String newJti = "new-jti-456";
        
        RefreshToken token = new RefreshToken(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "old-jti-123",
            "test-family",
            now.plus(1, ChronoUnit.DAYS),
            now.minus(5, ChronoUnit.DAYS),
            null,
            null, null, null, Instant.now()
        );

        RefreshToken rotated = token.rotate(newJti, newExpiry, now);

        assertThat(rotated.getId()).isNull(); // New token, no ID yet
        assertThat(rotated.getUserId()).isEqualTo(token.getUserId());
        assertThat(rotated.getJti()).isEqualTo(newJti);
        assertThat(rotated.getTokenFamily()).isEqualTo(token.getTokenFamily()); // Same family
        assertThat(rotated.getExpiresAt()).isEqualTo(newExpiry);
        assertThat(rotated.getCreatedAt()).isEqualTo(now);
        assertThat(rotated.getRevokedAt()).isNull();
        assertThat(rotated.isActive(now)).isTrue();
    }

    @Test
    void shouldReturnCorrectTokenData() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String jti = "test-jti-123";
        String tokenFamily = "test-family-456";
        Instant expiresAt = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant createdAt = Instant.now();

        RefreshToken token = new RefreshToken(id, userId, jti, tokenFamily, expiresAt, createdAt, null,
            null, null, null, createdAt);

        assertThat(token.getId()).isEqualTo(id);
        assertThat(token.getUserId()).isEqualTo(userId);
        assertThat(token.getJti()).isEqualTo(jti);
        assertThat(token.getTokenFamily()).isEqualTo(tokenFamily);
        assertThat(token.getExpiresAt()).isEqualTo(expiresAt);
        assertThat(token.getCreatedAt()).isEqualTo(createdAt);
        assertThat(token.getRevokedAt()).isNull();
    }
}
