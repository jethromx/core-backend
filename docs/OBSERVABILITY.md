# Observabilidad y Hardening

## 🔍 Correlation ID

### Descripción
Cada request tiene un identificador único que permite rastrear la operación a través de todos los logs y servicios.

### Uso
```bash
# Cliente envía header (opcional)
curl -H "X-Correlation-Id: abc-123" http://localhost:8080/api/v1/users/me

# Si no se envía, el sistema genera uno automáticamente
curl http://localhost:8080/api/v1/users/me
# Response incluye: X-Correlation-Id: 550e8400-e29b-41d4-a716-446655440000
```

### Logs
```
2026-02-12 12:00:00.123 [http-nio-8080-exec-1] INFO  c.m.c.i.observability.RequestLoggingFilter - [correlationId=abc-123] [requestId=req-456] [userId=admin] [GET /api/v1/users/me] - Request started
2026-02-12 12:00:00.234 [http-nio-8080-exec-1] INFO  c.m.c.i.observability.RequestLoggingFilter - [correlationId=abc-123] [requestId=req-456] [userId=admin] [GET /api/v1/users/me] - Request completed: 200 OK in 111ms
```

---

## 📊 Logging Estructurado

### MDC Keys
El sistema agrega automáticamente estas propiedades a cada log:

| Key | Descripción | Ejemplo |
|-----|-------------|---------|
| `correlationId` | ID único del request (puede venir del cliente) | `abc-123` |
| `requestId` | ID único generado por el servidor | `req-456` |
| `userId` | Username del usuario autenticado | `admin` o `anonymous` |
| `path` | Path del endpoint | `/api/v1/users/me` |
| `method` | Método HTTP | `GET` |

### Formato de Logs

**Desarrollo:**
```
2026-02-12 12:00:00.123 [thread] INFO  logger - [correlationId=abc] [requestId=req-1] [userId=admin] [GET /api/v1/users] - Message
```

**Producción (JSON):**
```json
{
  "@timestamp": "2026-02-12T12:00:00.123Z",
  "level": "INFO",
  "logger": "com.mx.core.application.service.UserService",
  "message": "User created successfully",
  "correlationId": "abc-123",
  "requestId": "req-456",
  "userId": "admin",
  "path": "/api/v1/users",
  "method": "POST"
}
```

### Archivos de Log
- `logs/core-backend.log` - Logs generales de aplicación (rotación diaria, 30 días)
- `logs/security.log` - Logs de autenticación/autorización (rotación diaria, 90 días)

---

## 🚦 Rate Limiting

### Configuración
Endpoints protegidos con límite de **5 requests por minuto por IP**:
- `POST /auth/login`
- `POST /auth/refresh`

### Respuesta
```bash
# Request 6 dentro del mismo minuto
HTTP/1.1 429 Too Many Requests
Content-Type: application/json

{
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Try again later."
}
```

### Detección de IP
El sistema detecta la IP real del cliente en este orden:
1. Header `X-Forwarded-For` (primer IP)
2. Header `X-Real-IP`
3. Remote Address directo

### Personalización
Para cambiar el límite, editar [RateLimitFilter.java](../src/main/java/com/mx/core/infrastructure/ratelimit/RateLimitFilter.java):
```java
private final RateLimitService rateLimitService = new RateLimitService(
    5,     // Capacidad: requests permitidos
    1,     // Duración: minutos
    ChronoUnit.MINUTES
);
```

---

## 🔒 Security Headers

### Headers Configurados
Todos los responses incluyen automáticamente:

| Header | Valor | Propósito |
|--------|-------|-----------|
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` | Fuerza HTTPS por 1 año |
| `X-Content-Type-Options` | `nosniff` | Previene MIME sniffing |
| `X-XSS-Protection` | `1; mode=block` | Protección contra XSS |
| `X-Frame-Options` | `DENY` | Previene clickjacking |
| `Content-Security-Policy` | `default-src 'self'; frame-ancestors 'none'` | Política de contenido |

### Verificación
```bash
curl -I http://localhost:8080/api/v1/users/me

HTTP/1.1 200 OK
Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Content-Type-Options: nosniff
X-XSS-Protection: 1; mode=block
X-Frame-Options: DENY
Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
X-Correlation-Id: 550e8400-e29b-41d4-a716-446655440000
```

---

## 🌐 CORS

### Configuración Actual
En [SecurityConfig.java](../src/main/java/com/mx/core/interfaces/security/SecurityConfig.java):
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:3000"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### Configuración por Ambiente
Para producción, cambiar `allowedOrigins` en el `CorsConfigurationSource`:

**Opción 1: Hardcoded**
```java
// Desarrollo
configuration.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:3001"));

// Producción
configuration.setAllowedOrigins(List.of("https://app.example.com"));
```

**Opción 2: Por variable de entorno (recomendado)**
```java
@Value("${cors.allowed-origins}")
private String allowedOrigins;

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
    // ... resto de configuración
}
```

En `application.yml`:
```yaml
# application-dev.yml
cors:
  allowed-origins: http://localhost:3000,http://localhost:3001

# application-prod.yml
cors:
  allowed-origins: https://app.example.com,https://www.example.com
```

---

## 📝 Orden de Filtros

Los filtros se ejecutan en este orden:
1. **CorrelationIdFilter** (`HIGHEST_PRECEDENCE`) - Genera/captura correlation ID
2. **RequestLoggingFilter** (`@Order(2)`) - Logging estructurado
3. **RateLimitFilter** (`@Order(3)`) - Rate limiting
4. **JwtAuthenticationFilter** (Spring Security) - Autenticación JWT
5. **Spring Security Filters** - Autorización, CORS, Security Headers

---

## 🧪 Testing

### Test Manual - Correlation ID
```bash
# Sin correlation ID (genera automáticamente)
curl -v http://localhost:8080/api/v1/users/me

# Con correlation ID personalizado
curl -v -H "X-Correlation-Id: my-trace-123" http://localhost:8080/api/v1/users/me
# Response incluirá: X-Correlation-Id: my-trace-123
```

### Test Manual - Rate Limiting
```bash
# Loop para probar rate limit
for i in {1..10}; do
  echo "Request $i:"
  curl -s -o /dev/null -w "%{http_code}\n" \
    -X POST http://localhost:8080/auth/login \
    -H "Content-Type: application/json" \
    -d '{"email":"test@test.com","password":"wrong"}'
  sleep 1
done

# Esperado:
# Requests 1-5: 401 (Unauthorized - credenciales incorrectas)
# Requests 6-10: 429 (Too Many Requests - rate limit)
```

### Test Manual - Security Headers
```bash
curl -I http://localhost:8080/api/v1/users/me | grep -E "(Strict-Transport|X-Content-Type|X-Frame|Content-Security)"
```

### Tests Unitarios
```bash
./gradlew test
# 138 tests pasan con 98% coverage
```

---

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────────────┐
│                   Request                        │
└───────────────────┬─────────────────────────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │ CorrelationIdFilter   │ (Order: HIGHEST_PRECEDENCE)
        │ - Genera/captura ID   │
        │ - Agrega a MDC        │
        └───────────┬───────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │ RequestLoggingFilter  │ (Order: 2)
        │ - Log inicio request  │
        │ - Agrega userId, path │
        │ - Log fin con timing  │
        └───────────┬───────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │   RateLimitFilter     │ (Order: 3)
        │ - Verifica límite     │
        │ - 429 si excede       │
        └───────────┬───────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │ JwtAuthenticationFilt │ (Spring Security)
        │ - Valida JWT token    │
        │ - Carga UserDetails   │
        └───────────┬───────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │  Spring Security      │
        │ - Autorización RBAC   │
        │ - CORS                │
        │ - Security Headers    │
        └───────────┬───────────┘
                    │
                    ▼
        ┌───────────────────────┐
        │     Controller        │
        │     Service           │
        │     Repository        │
        └───────────────────────┘
```

---

## 📦 Dependencias Agregadas

```gradle
// Rate Limiting
implementation 'com.bucket4j:bucket4j-core:8.10.1'

// JSON Logging (opcional para producción)
// implementation 'net.logstash.logback:logstash-logback-encoder:7.4'
```

---

## 📈 Métricas con Micrometer

### Descripción
El sistema recopila métricas de negocio y técnicas usando Micrometer, exportadas en formato Prometheus.

### Métricas Personalizadas

#### Autenticación
| Métrica | Tipo | Descripción | Tags |
|---------|------|-------------|------|
| `auth.login.failed` | Counter | Intentos de login fallidos | `reason` (USER_NOT_FOUND, USER_DISABLED, INVALID_PASSWORD) |
| `auth.login.success` | Counter | Logins exitosos | - |
| `auth.logout` | Counter | Logouts realizados | - |
| `auth.token.refresh` | Counter | Refresh tokens renovados | - |
| `auth.token.reuse.detected` | Counter | Detección de token reusado (seguridad) | - |

#### Rendimiento
| Métrica | Tipo | Descripción | Tags |
|---------|------|-------------|------|
| `http.endpoint.latency` | Timer | Tiempo de respuesta de endpoints | `controller`, `method`, `status` |

#### Seguridad
| Métrica | Tipo | Descripción | Tags |
|---------|------|-------------|------|
| `ratelimit.exceeded` | Counter | Rate limit excedido | `endpoint` |
| `audit.event` | Counter | Eventos de auditoría | `type`, `success` |

### Endpoints de Métricas

```bash
# Listar todas las métricas disponibles
curl http://localhost:8080/actuator/metrics

# Ver métricas específicas
curl http://localhost:8080/actuator/metrics/auth.login.failed
curl http://localhost:8080/actuator/metrics/http.endpoint.latency

# Formato Prometheus (para scraping)
curl http://localhost:8080/actuator/prometheus
```

### Ejemplo de Respuesta

**Métricas de Login Fallido:**
```json
{
  "name": "auth.login.failed",
  "description": "Number of failed login attempts",
  "baseUnit": null,
  "measurements": [
    {
      "statistic": "COUNT",
      "value": 5.0
    }
  ],
  "availableTags": [
    {
      "tag": "reason",
      "values": [
        "INVALID_PASSWORD",
        "USER_NOT_FOUND", 
        "USER_DISABLED"
      ]
    }
  ]
}
```

**Métricas de Latencia:**
```json
{
  "name": "http.endpoint.latency",
  "description": "Execution time for REST endpoints",
  "baseUnit": "seconds",
  "measurements": [
    {
      "statistic": "COUNT",
      "value": 120.0
    },
    {
      "statistic": "TOTAL_TIME",
      "value": 15.234
    },
    {
      "statistic": "MAX",
      "value": 0.856
    }
  ],
  "availableTags": [
    {
      "tag": "controller",
      "values": ["AuthController", "UserController"]
    },
    {
      "tag": "method", 
      "values": ["login", "getProfile"]
    },
    {
      "tag": "status",
      "values": ["success", "error"]
    }
  ]
}
```

### Integración con Prometheus

**prometheus.yml:**
```yaml
scrape_configs:
  - job_name: 'core-backend'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
    scrape_interval: 15s
```

### Métricas Estándar de Spring Boot

Además de las métricas personalizadas, Spring Boot Actuator expone automáticamente:

- **JVM**: `jvm.memory.used`, `jvm.gc.pause`, `jvm.threads.live`
- **HTTP**: `http.server.requests` (requests totales con tags method, status, uri)
- **Tomcat**: `tomcat.sessions.active.current`, `tomcat.threads.busy`
- **System**: `system.cpu.usage`, `process.uptime`
- **Database**: `jdbc.connections.active`, `hikaricp.connections.usage`

### Percentiles y Histogramas

La configuración en `application.yml` habilita:
- **Percentiles**: P50, P95, P99 para latencia HTTP
- **Histogramas**: Distribución de tiempos de respuesta

```yaml
management:
  metrics:
    distribution:
      percentiles-histogram:
        http.server.requests: true
      percentiles:
        http.server.requests: 0.5, 0.95, 0.99
```

### Grafana Dashboard

Ejemplo de queries PromQL para Grafana:

```promql
# Rate de logins fallidos por minuto
rate(auth_login_failed_total[1m])

# P95 de latencia de endpoints
histogram_quantile(0.95, rate(http_endpoint_latency_seconds_bucket[5m]))

# Tasa de detección de token reuse (alerta de seguridad)
rate(auth_token_reuse_detected_total[5m])

# CPU usage
system_cpu_usage

# Memory usage
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}
```

### Agregar Nuevas Métricas

Para agregar métricas personalizadas, inyecta `MetricsService` en tu servicio:

```java
@Service
@RequiredArgsConstructor
public class MyService {
    private final MetricsService metricsService;
    
    public void myBusinessLogic() {
        try {
            // Tu lógica
            metricsService.recordAuditEvent("MY_EVENT", true);
        } catch (Exception e) {
            metricsService.recordAuditEvent("MY_EVENT", false);
            throw e;
        }
    }
}
```

**Métodos disponibles en MetricsService:**
- `recordLoginFailed(String reason)`
- `recordLoginSuccess()`
- `recordLogout()`
- `recordTokenRefresh()`
- `recordTokenReuseDetected()`
- `recordRateLimitExceeded(String endpoint)`
- `recordAuditEvent(String type, boolean success)`
- `startTimer()` / `stopTimer(Timer.Sample sample, String timerName)`

---

## ✅ Checklist de Producción

- [x] Correlation ID implementado
- [x] Logging estructurado con MDC
- [x] Métricas personalizadas de negocio (login, logout, refresh)
- [x] Métricas de latencia por endpoint (AOP)
- [x] Exportación Prometheus habilitada
- [x] Percentiles y histogramas configurados
- [x] Rate limiting en endpoints de auth
- [x] Security headers configurados
- [x] CORS configurado
- [ ] Variable de entorno para CORS origins (recomendado)
- [ ] Logstash encoder para logs JSON en prod (opcional)
- [ ] Integración con APM/tracing distribuido (opcional)
- [ ] Alertas por rate limiting excesivo (opcional)
- [ ] Grafana dashboard configurado (opcional)

---

## 🔧 Configuración Avanzada

### Habilitar JSON Logs en Producción
1. Agregar dependencia en `build.gradle`:
```gradle
implementation 'net.logstash.logback:logstash-logback-encoder:7.4'
```

2. El perfil `prod` en `logback-spring.xml` ya está configurado para usar JSON.

### Integración con Distributed Tracing
El `correlationId` puede integrarse con:
- **Zipkin/Jaeger**: Propagar como `traceId`
- **Elastic APM**: Usar como `transaction.id`
- **Datadog**: Incluir en logs y trazas

Ejemplo con Sleuth (Spring Cloud):
```gradle
implementation 'org.springframework.cloud:spring-cloud-starter-sleuth'
```

```java
// Sleuth automáticamente usará el correlationId del MDC
```

---

## 📚 Referencias

- [Spring Security Headers](https://docs.spring.io/spring-security/reference/features/exploits/headers.html)
- [Bucket4j Rate Limiting](https://bucket4j.com/)
- [MDC (Mapped Diagnostic Context)](https://logback.qos.ch/manual/mdc.html)
- [OWASP Security Headers](https://owasp.org/www-project-secure-headers/)
