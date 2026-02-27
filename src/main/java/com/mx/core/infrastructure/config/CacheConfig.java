package com.mx.core.infrastructure.config;

import java.time.Duration;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Configuración de caché usando Caffeine (caché en memoria de alto rendimiento).
 * 
 * Para producción, se puede cambiar fácilmente a Redis implementando un
 * RedisCacheManager en lugar de CaffeineCacheManager.
 * 
 * Cachés definidos:
 * - roles: Lista y detalle de roles
 * - roleById: Roles individuales por ID
 * - roleByName: Roles individuales por nombre
 * - userRoles: Roles de un usuario específico
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Nombres de cachés utilizados en la aplicación.
     * Usar estas constantes en las anotaciones @Cacheable, @CacheEvict, etc.
     */
    public static final String ROLES_CACHE = "roles";
    public static final String ROLE_BY_ID_CACHE = "roleById";
    public static final String ROLE_BY_NAME_CACHE = "roleByName";
    public static final String USER_ROLES_CACHE = "userRoles";
    public static final String PERMISSIONS_CACHE = "permissions";

    // Lottery caches
    public static final String LOTTERY_FREQUENCY_CACHE = "lottery-frequency";
    public static final String LOTTERY_PAIRS_CACHE = "lottery-pairs";
    public static final String LOTTERY_TRIOS_CACHE = "lottery-trios";
    public static final String LOTTERY_DECADES_CACHE = "lottery-decades";
    public static final String LOTTERY_SUMS_CACHE = "lottery-sums";
    public static final String LOTTERY_EVENODD_CACHE = "lottery-evenodd";

    /**
     * Configuración del CacheManager con Caffeine.
     * 
     * Configuración por defecto:
     * - TTL: 30 minutos (expireAfterWrite)
     * - Máximo 1000 entradas por caché
     * - Eviction policy: LRU (Least Recently Used)
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            ROLES_CACHE,
            ROLE_BY_ID_CACHE,
            ROLE_BY_NAME_CACHE,
            USER_ROLES_CACHE,
            PERMISSIONS_CACHE,
            LOTTERY_FREQUENCY_CACHE,
            LOTTERY_PAIRS_CACHE,
            LOTTERY_TRIOS_CACHE,
            LOTTERY_DECADES_CACHE,
            LOTTERY_SUMS_CACHE,
            LOTTERY_EVENODD_CACHE
        );
        
        cacheManager.setCaffeine(caffeineCacheBuilder());
        return cacheManager;
    }

    /**
     * Builder de Caffeine con configuración optimizada.
     */
    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(30))  // TTL de 30 minutos
            .maximumSize(1000)                          // Máximo 1000 entradas
            .recordStats();                             // Habilitar estadísticas de caché
    }

    /**
     * Configuración alternativa por caché (ejemplo avanzado).
     * Descomenta si necesitas TTLs diferentes por caché.
     */
    /*
    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        
        List<CaffeineCache> caches = Arrays.asList(
            buildCache(ROLES_CACHE, Duration.ofMinutes(30), 100),
            buildCache(ROLE_BY_ID_CACHE, Duration.ofMinutes(30), 500),
            buildCache(ROLE_BY_NAME_CACHE, Duration.ofMinutes(30), 500),
            buildCache(USER_ROLES_CACHE, Duration.ofMinutes(15), 1000),
            buildCache(PERMISSIONS_CACHE, Duration.ofHours(1), 100)
        );
        
        cacheManager.setCaches(caches);
        return cacheManager;
    }
    
    private CaffeineCache buildCache(String name, Duration ttl, int maxSize) {
        return new CaffeineCache(name, Caffeine.newBuilder()
            .expireAfterWrite(ttl)
            .maximumSize(maxSize)
            .recordStats()
            .build());
    }
    */
}
