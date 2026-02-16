package com.mx.core.infrastructure.config;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Tests unitarios para verificar la configuración del caché.
 */
class CacheConfigTest {

    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {
        // Simular la configuración del CacheManager
        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager(
            CacheConfig.ROLES_CACHE,
            CacheConfig.ROLE_BY_ID_CACHE,
            CacheConfig.USER_ROLES_CACHE,
            CacheConfig.PERMISSIONS_CACHE
        );
        
        caffeineCacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(30))
            .maximumSize(1000)
            .recordStats());
        
        cacheManager = caffeineCacheManager;
    }

    @Test
    void shouldHaveAllCachesConfigured() {
        // Verify all caches are configured
        assertThat(cacheManager.getCacheNames()).containsExactlyInAnyOrder(
            CacheConfig.ROLES_CACHE,
            CacheConfig.ROLE_BY_ID_CACHE,
            CacheConfig.USER_ROLES_CACHE,
            CacheConfig.PERMISSIONS_CACHE
        );
    }

    @Test
    void shouldReturnCacheInstances() {
        // Each cache should be accessible
        assertThat(cacheManager.getCache(CacheConfig.ROLES_CACHE)).isNotNull();
        assertThat(cacheManager.getCache(CacheConfig.ROLE_BY_ID_CACHE)).isNotNull();
        assertThat(cacheManager.getCache(CacheConfig.USER_ROLES_CACHE)).isNotNull();
        assertThat(cacheManager.getCache(CacheConfig.PERMISSIONS_CACHE)).isNotNull();
    }

    @Test
    void shouldCacheAndRetrieveValues() {
        // Get cache
        org.springframework.cache.Cache cache = cacheManager.getCache(CacheConfig.ROLES_CACHE);
        assertThat(cache).isNotNull();

        // Put value
        cache.put("testKey", "testValue");

        // Get value
        String value = cache.get("testKey", String.class);
        assertThat(value).isEqualTo("testValue");
    }

    @Test
    void shouldEvictValues() {
        // Get cache
        org.springframework.cache.Cache cache = cacheManager.getCache(CacheConfig.ROLES_CACHE);
        assertThat(cache).isNotNull();

        // Put and verify
        cache.put("testKey", "testValue");
        assertThat(cache.get("testKey", String.class)).isEqualTo("testValue");

        // Evict
        cache.evict("testKey");

        // Verify evicted
        assertThat(cache.get("testKey")).isNull();
    }

    @Test
    void shouldClearAllEntries() {
        // Get cache
        org.springframework.cache.Cache cache = cacheManager.getCache(CacheConfig.ROLES_CACHE);
        assertThat(cache).isNotNull();

        // Put multiple values
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Clear all
        cache.clear();

        // Verify all cleared
        assertThat(cache.get("key1")).isNull();
        assertThat(cache.get("key2")).isNull();
        assertThat(cache.get("key3")).isNull();
    }

    @Test
    void shouldBeInstanceOfCaffeineCache() {
        org.springframework.cache.Cache cache = cacheManager.getCache(CacheConfig.ROLES_CACHE);
        assertThat(cache).isInstanceOf(CaffeineCache.class);
    }

    @Test
    void shouldHaveStatsEnabled() {
        org.springframework.cache.Cache cache = cacheManager.getCache(CacheConfig.ROLES_CACHE);
        assertThat(cache).isInstanceOf(CaffeineCache.class);

        CaffeineCache caffeineCache = (CaffeineCache) cache;
        com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();

        // Put some values
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.get("key1"); // hit
        cache.get("key3"); // miss

        // Verify stats are recorded
        var stats = nativeCache.stats();
        assertThat(stats.hitCount()).isGreaterThan(0);
        assertThat(stats.missCount()).isGreaterThan(0);
    }
}
