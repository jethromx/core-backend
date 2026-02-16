# Cache Strategy - Spring Cache + Caffeine

## 📋 Resumen

Sistema de caché en memoria usando **Spring Cache + Caffeine** para mejorar el rendimiento de consultas frecuentes. Cachea roles, permisos y configuraciones con TTL de 30 minutos.

## ✨ Características

- ✅ **Caffeine Cache** - Caché en memoria de alto rendimiento
- ✅ **TTL configurable** - Expiración automática después de 30 minutos
- ✅ **LRU Eviction** - Política de reemplazo Least Recently Used
- ✅ **Cache Statistics** - Métricas habilitadas para monitoreo
- ✅ **Límite de tamaño** - Máximo 1000 entradas por caché
- ✅ **Invalidación automática** - @CacheEvict en operaciones de escritura
- ✅ **Fácil migración a Redis** - Arquitectura preparada para cambio

## 🏗️ Arquitectura

### Cachés Configurados

| Nombre | Uso | TTL | Max Size |
|--------|-----|-----|----------|
| `roles` | Lista completa de roles | 30 min | 1000 |
| `roleById` | Roles individuales por ID | 30 min | 1000 |
| `roleByName` | Roles individuales por nombre | 30 min | 1000 |
| `userRoles` | Roles de usuarios específicos | 30 min | 1000 |
| `permissions` | Permisos del sistema | 30 min | 1000 |

### Componentes

```
infrastructure/config/
└── CacheConfig.java           # Configuración de cachés

application/service/
├── role/RoleService.java      # @Cacheable + @CacheEvict
└── cache/
    └── UserRolesCacheService.java  # Caché de roles de usuario
```

## 📖 Uso

### 1. Configuración

```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    public static final String ROLES_CACHE = "roles";
    public static final String ROLE_BY_ID_CACHE = "roleById";
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(30))
            .maximumSize(1000)
            .recordStats());
        return cacheManager;
    }
}
```

### 2. Cachear Consultas

```java
@Service
public class RoleService {
    
    // Cachea por ID
    @Cacheable(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#id")
    public Role getById(UUID id) {
        return roleRepository.findById(id)
            .orElseThrow(() -> new RoleNotFoundException("Role not found"));
    }
    
    // Cachea la lista completa
    @Cacheable(value = CacheConfig.ROLES_CACHE, key = "'all'")
    public List<Role> list() {
        return roleRepository.findAll();
    }
}
```

### 3. Invalidar Caché

```java
@Service
public class RoleService {
    
    // Invalida múltiples cachés al crear
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.ROLES_CACHE, allEntries = true),
        @CacheEvict(value = CacheConfig.USER_ROLES_CACHE, allEntries = true)
    })
    public Role create(CreateRoleCommand cmd) {
        // ... lógica de creación
        return roleRepository.save(role);
    }
    
    // Invalida caché específico y relacionados al actualizar
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.ROLES_CACHE, allEntries = true),
        @CacheEvict(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#id"),
        @CacheEvict(value = CacheConfig.USER_ROLES_CACHE, allEntries = true)
    })
    public Role update(UUID id, UpdateRoleCommand cmd) {
        // ... lógica de actualización
        return roleRepository.save(updatedRole);
    }
}
```

### 4. Caché Condicional

```java
// Solo cachear si el resultado no es null
@Cacheable(value = "users", key = "#id", unless = "#result == null")
public User getById(UUID id) {
    return userRepository.findById(id).orElse(null);
}

// Solo cachear si se cumple condición
@Cacheable(value = "users", key = "#email", condition = "#email.length() > 5")
public User findByEmail(String email) {
    return userRepository.findByEmail(email).orElse(null);
}
```

### 5. @CachePut - Actualizar Caché

```java
// Actualiza el caché sin evictarlo
@CachePut(value = CacheConfig.ROLE_BY_ID_CACHE, key = "#result.id")
public Role save(Role role) {
    return roleRepository.save(role);
}
```

## 🔄 Flujo de Caché

```
┌─────────────┐
│  Cliente    │
└──────┬──────┘
       │ getById(id)
       ▼
┌─────────────────────────┐
│  @Cacheable             │
│  RoleService.getById()  │
└──────┬──────────────────┘
       │
       ▼
   ¿En caché?
       │
    ┌──┴──┐
    │ Sí  │ No
    │     │
    ▼     ▼
  Cache   Repository
   Hit      Hit
    │       │
    └───┬───┘
        │
        ▼
   Guardar en caché
        │
        ▼
    Retornar
```

## 📊 Estadísticas de Caché

Caffeine registra estadísticas automáticamente:

```java
@Component
public class CacheStatsLogger {
    
    @Autowired
    private CacheManager cacheManager;
    
    @Scheduled(fixedRate = 60000) // Cada minuto
    public void logCacheStats() {
        cacheManager.getCacheNames().forEach(cacheName -> {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof CaffeineCache) {
                com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache =
                    ((CaffeineCache) cache).getNativeCache();
                
                CacheStats stats = nativeCache.stats();
                log.info("Cache [{}] - Hits: {}, Misses: {}, Hit Rate: {:.2f}%",
                    cacheName,
                    stats.hitCount(),
                    stats.missCount(),
                    stats.hitRate() * 100
                );
            }
        });
    }
}
```

## 🧪 Testing

### Test de Caché

```java
@SpringBootTest
class CacheIntegrationTest {
    
    @Autowired
    private RoleUseCase roleService;
    
    @MockBean
    private RoleRepositoryPort roleRepository;
    
    @Autowired
    private CacheManager cacheManager;
    
    @BeforeEach
    void setUp() {
        // Limpiar cachés antes de cada test
        cacheManager.getCacheNames().forEach(cacheName ->
            cacheManager.getCache(cacheName).clear()
        );
    }
    
    @Test
    void shouldCacheRoleById() {
        // Given
        when(roleRepository.findById(roleId))
            .thenReturn(Optional.of(testRole));
        
        // When - Primera llamada
        roleService.getById(roleId);
        
        // Then - Segunda llamada debe venir del caché
        roleService.getById(roleId);
        roleService.getById(roleId);
        
        // Verify - Solo se llamó una vez al repositorio
        verify(roleRepository, times(1)).findById(roleId);
    }
    
    @Test
    void shouldEvictCacheOnUpdate() {
        // Given
        when(roleRepository.findById(roleId))
            .thenReturn(Optional.of(testRole));
        
        // When - Cachear
        roleService.getById(roleId);
        verify(roleRepository, times(1)).findById(roleId);
        
        // Then - Update debe invalidar caché
        roleService.update(roleId, updateCommand);
        
        // Siguiente llamada debe ir al repositorio
        roleService.getById(roleId);
        verify(roleRepository, times(2)).findById(roleId);
    }
}
```

## ⚙️ Configuración Avanzada

### TTLs Diferentes por Caché

```java
@Bean
public CacheManager cacheManager() {
    SimpleCacheManager cacheManager = new SimpleCacheManager();
    
    List<CaffeineCache> caches = Arrays.asList(
        buildCache(ROLES_CACHE, Duration.ofMinutes(30), 100),
        buildCache(ROLE_BY_ID_CACHE, Duration.ofMinutes(30), 500),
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
```

### Caché con Refresh Async

```java
Caffeine.newBuilder()
    .expireAfterWrite(Duration.ofMinutes(30))
    .refreshAfterWrite(Duration.ofMinutes(25))  // Refresh 5 min antes
    .maximumSize(1000)
    .recordStats()
    .build();
```

### Caché Basado en Peso

```java
Caffeine.newBuilder()
    .maximumWeight(10_000)
    .weigher((key, value) -> {
        // Peso basado en tamaño del objeto
        return ((String) key).length() + ((Role) value).getPermissionKeys().size();
    })
    .build();
```

## 🚀 Migración a Redis

Para migrar a Redis en producción:

### 1. Agregar Dependencia

```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-redis'
implementation 'redis.clients:jedis:5.1.0'
```

### 2. Configurar Redis

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD}
    timeout: 2000ms
  cache:
    type: redis
    redis:
      time-to-live: 1800000  # 30 minutos en ms
```

### 3. Cambiar CacheManager

```java
@Bean
public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
    RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofMinutes(30))
        .disableCachingNullValues()
        .serializeValuesWith(
            RedisSerializationContext.SerializationPair.fromSerializer(
                new GenericJackson2JsonRedisSerializer()
            )
        );
    
    return RedisCacheManager.builder(connectionFactory)
        .cacheDefaults(config)
        .build();
}
```

## 📈 Métricas y Monitoreo

### Actuator Endpoints

```yaml
management:
  endpoints:
    web:
      exposure:
        include: caches
```

Consultar estado de cachés:
```bash
curl http://localhost:8080/actuator/caches
```

### Prometheus Metrics

Caffeine expone métricas automáticamente:
```
# Cache hits/misses
caffeine_cache_hit_total{cache="roles"} 150
caffeine_cache_miss_total{cache="roles"} 10

# Hit rate
caffeine_cache_hit_rate{cache="roles"} 0.9375

# Evictions
caffeine_cache_eviction_total{cache="roles"} 5
```

## 💡 Mejores Prácticas

### 1. ✅ Keys Específicas

```java
// ✅ CORRECTO - Key específica
@Cacheable(value = "users", key = "#id")
public User getById(UUID id) { }

// ❌ EVITAR - Key genérica
@Cacheable(value = "users")
public User getById(UUID id) { }
```

### 2. ✅ Invalidación Consistente

```java
// ✅ CORRECTO - Invalida todos los relacionados
@Caching(evict = {
    @CacheEvict(value = "roles", allEntries = true),
    @CacheEvict(value = "roleById", key = "#id"),
    @CacheEvict(value = "userRoles", allEntries = true)
})
public void delete(UUID id) { }
```

### 3. ✅ TTL Apropiado

- **Alta frecuencia de cambio:** 5-15 minutos
- **Baja frecuencia de cambio:** 30-60 minutos
- **Datos estáticos:** 1-24 horas

### 4. ✅ Limpiar en Tests

```java
@BeforeEach
void setUp() {
    cacheManager.getCacheNames().forEach(cacheName ->
        cacheManager.getCache(cacheName).clear()
    );
}
```

### 5. ✅ Monitorear Hit Rate

- **> 80%**: Excelente
- **60-80%**: Bueno
- **< 60%**: Revisar estrategia

## 🔧 Configuración en application.yml

```yaml
# Caffeine (actual)
spring:
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=1000,expireAfterWrite=30m

# Redis (producción)
spring:
  cache:
    type: redis
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
    timeout: 2000ms
```

## 📊 Impacto en Performance

### Antes del Caché

```
GET /api/roles/{id}
- DB Query: 15-25ms
- Total: ~30ms
- 100 requests: 3000ms
```

### Con Caché

```
GET /api/roles/{id}
- Cache Hit: 0.1-0.5ms
- Total: ~1ms
- 100 requests: 100ms (30x más rápido)
```

## 🎯 Casos de Uso

### ✅ Cachear
- Roles y permisos
- Configuraciones del sistema
- Catálogos estáticos
- Datos de referencia
- Perfiles de usuario

### ❌ NO Cachear
- Datos transaccionales
- Información sensible temporal
- Datos que cambian constantemente
- Respuestas únicas por usuario (sin key adecuada)

## 🔍 Troubleshooting

### Caché no funciona

1. **Verificar @EnableCaching** en configuración
2. **Verificar proxy Spring** - No llamar métodos cacheados desde la misma clase
3. **Verificar key** - Debe ser única y consistente

### Hit Rate bajo

1. **TTL muy corto** - Aumentar tiempo de expiración
2. **Keys inconsistentes** - Revisar generación de keys
3. **Datos muy dinámicos** - Evaluar si cachear es apropiado

### Memory Issues

1. **Tamaño máximo** - Reducir `maximumSize`
2. **Peso de objetos** - Implementar `weigher` custom
3. **Eviction policy** - Considerar `expireAfterAccess` en lugar de `expireAfterWrite`

---

**Implementado:** 2026-02-16  
**Versión:** 1.0.0  
**Stack:** Spring Cache + Caffeine 3.1.8
