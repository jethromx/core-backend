package com.mx.core.infrastructure.ratelimit;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.bucket4j.Bucket;

class RateLimitServiceTest {

    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService();
    }

    @Test
    void tryConsume_WithinLimit_ReturnsTrue() {
        // Given
        String key = "user:test@example.com";
        int capacity = 5;
        Duration refillDuration = Duration.ofMinutes(1);

        // When
        boolean result1 = rateLimitService.tryConsume(key, capacity, refillDuration);
        boolean result2 = rateLimitService.tryConsume(key, capacity, refillDuration);

        // Then
        assertThat(result1).isTrue();
        assertThat(result2).isTrue();
    }

    @Test
    void tryConsume_ExceedsLimit_ReturnsFalse() {
        // Given
        String key = "user:test@example.com";
        int capacity = 3;
        Duration refillDuration = Duration.ofMinutes(1);

        // When - Consume all tokens
        rateLimitService.tryConsume(key, capacity, refillDuration);
        rateLimitService.tryConsume(key, capacity, refillDuration);
        rateLimitService.tryConsume(key, capacity, refillDuration);
        
        // Then - Next attempt should fail
        boolean result = rateLimitService.tryConsume(key, capacity, refillDuration);
        assertThat(result).isFalse();
    }

    @Test
    void resolveBucket_SameKey_ReturnsSameBucket() {
        // Given
        String key = "user:test@example.com";
        int capacity = 5;
        Duration refillDuration = Duration.ofMinutes(1);

        // When
        Bucket bucket1 = rateLimitService.resolveBucket(key, capacity, refillDuration);
        Bucket bucket2 = rateLimitService.resolveBucket(key, capacity, refillDuration);

        // Then
        assertThat(bucket1).isSameAs(bucket2);
    }

    @Test
    void resolveBucket_DifferentKeys_ReturnsDifferentBuckets() {
        // Given
        String key1 = "user:user1@example.com";
        String key2 = "user:user2@example.com";
        int capacity = 5;
        Duration refillDuration = Duration.ofMinutes(1);

        // When
        Bucket bucket1 = rateLimitService.resolveBucket(key1, capacity, refillDuration);
        Bucket bucket2 = rateLimitService.resolveBucket(key2, capacity, refillDuration);

        // Then
        assertThat(bucket1).isNotSameAs(bucket2);
    }

    @Test
    void tryConsume_DifferentKeys_IndependentLimits() {
        // Given
        String key1 = "user:user1@example.com";
        String key2 = "user:user2@example.com";
        int capacity = 2;
        Duration refillDuration = Duration.ofMinutes(1);

        // When - Exhaust bucket1
        rateLimitService.tryConsume(key1, capacity, refillDuration);
        rateLimitService.tryConsume(key1, capacity, refillDuration);
        boolean bucket1Exhausted = rateLimitService.tryConsume(key1, capacity, refillDuration);

        // Then - bucket2 should still work
        boolean bucket2Available = rateLimitService.tryConsume(key2, capacity, refillDuration);
        
        assertThat(bucket1Exhausted).isFalse();
        assertThat(bucket2Available).isTrue();
    }

    @Test
    void tryConsume_SingleCapacity_AllowsOneRequest() {
        // Given
        String key = "user:test@example.com";
        int capacity = 1;
        Duration refillDuration = Duration.ofMinutes(1);

        // When
        boolean first = rateLimitService.tryConsume(key, capacity, refillDuration);
        boolean second = rateLimitService.tryConsume(key, capacity, refillDuration);

        // Then
        assertThat(first).isTrue();
        assertThat(second).isFalse();
    }

    @Test
    void tryConsume_HighCapacity_AllowsMultipleRequests() {
        // Given
        String key = "user:test@example.com";
        int capacity = 100;
        Duration refillDuration = Duration.ofMinutes(1);

        // When - Try 50 requests
        int successCount = 0;
        for (int i = 0; i < 50; i++) {
            if (rateLimitService.tryConsume(key, capacity, refillDuration)) {
                successCount++;
            }
        }

        // Then
        assertThat(successCount).isEqualTo(50);
    }

    @Test
    void resolveBucket_CreatesNewBucketOnFirstCall() {
        // Given
        String key = "user:new@example.com";
        int capacity = 5;
        Duration refillDuration = Duration.ofMinutes(1);

        // When
        Bucket bucket = rateLimitService.resolveBucket(key, capacity, refillDuration);

        // Then
        assertThat(bucket).isNotNull();
        assertThat(bucket.getAvailableTokens()).isEqualTo(capacity);
    }

    @Test
    void tryConsume_DifferentCapacities_UsesSameConfig() {
        // Given
        String key = "user:test@example.com";
        int capacity = 5;
        Duration refillDuration = Duration.ofMinutes(1);

        // When - First create bucket with capacity 5
        rateLimitService.tryConsume(key, capacity, refillDuration);
        
        // Then - Subsequent calls with different capacity use cached bucket
        Bucket bucket1 = rateLimitService.resolveBucket(key, capacity, refillDuration);
        Bucket bucket2 = rateLimitService.resolveBucket(key, 10, refillDuration); // Different capacity
        
        assertThat(bucket1).isSameAs(bucket2); // Same bucket is returned
    }
}
