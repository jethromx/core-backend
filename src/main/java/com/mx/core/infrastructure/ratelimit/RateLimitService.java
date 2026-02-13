package com.mx.core.infrastructure.ratelimit;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;

@Component
public class RateLimitService {

    private static final Logger log = LoggerFactory.getLogger(RateLimitService.class);

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    public Bucket resolveBucket(String key, int capacity, Duration refillDuration) {
        return cache.computeIfAbsent(key, k -> createNewBucket(capacity, refillDuration));
    }

    private Bucket createNewBucket(int capacity, Duration refillDuration) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillGreedy(capacity, refillDuration)
                .build();
        
        BucketConfiguration configuration = BucketConfiguration.builder()
                .addLimit(limit)
                .build();
        
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    public boolean tryConsume(String key, int capacity, Duration refillDuration) {
        Bucket bucket = resolveBucket(key, capacity, refillDuration);
        boolean consumed = bucket.tryConsume(1);
        
        if (!consumed) {
            log.warn("Rate limit exceeded for key: {}", key);
        }
        
        return consumed;
    }
}
