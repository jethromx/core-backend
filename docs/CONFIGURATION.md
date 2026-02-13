# ⚙️ Guía de Configuración - Core Backend

Esta guía documenta todas las variables de configuración disponibles en el proyecto.

---

## 📋 Tabla de Contenidos

- [Variables de Entorno](#-variables-de-entorno)
- [Configuración de Base de Datos](#-configuración-de-base-de-datos)
- [Configuración de Seguridad JWT](#-configuración-de-seguridad-jwt)
- [Configuración de CORS](#-configuración-de-cors)
- [Configuración de Logging](#-configuración-de-logging)
- [Configuración de Seeds](#-configuración-de-seeds)
- [Configuración de Rate Limiting](#-configuración-de-rate-limiting)
- [Configuración de Actuator](#-configuración-de-actuator)
- [Perfiles de Spring](#-perfiles-de-spring)
- [Ejemplos de Configuración](#-ejemplos-de-configuración)

---

## 🌍 Variables de Entorno

### Variables Principales

| Variable | Descripción | Valor por Defecto | Requerido |
|----------|-------------|-------------------|-----------|
| `DB_URL` | URL de conexión a PostgreSQL | `jdbc:postgresql://localhost:5432/core` | ✅ |
| `DB_USER` | Usuario de base de datos | `core` | ✅ |
| `DB_PASS` | Contraseña de base de datos | `core` | ✅ |
| `JWT_SECRET` | Secreto para firmar JWT (min 32 chars) | `change-me-change-me-change-me-change-me` | ✅ |
| `JWT_ISSUER` | Nombre del emisor de tokens | `core-api` | ❌ |
| `JWT_ACCESS_TTL_MIN` | Tiempo de vida del access token (minutos) | `15` | ❌ |
| `JWT_REFRESH_TTL_DAYS` | Tiempo de vida del refresh token (días) | `30` | ❌ |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos (separados por coma) | `http://localhost:3000` | ❌ |
| `SERVER_PORT` | Puerto donde corre la aplicación | `8080` | ❌ |

### Cómo Usar Variables de Entorno

#### En desarrollo (macOS/Linux)

```bash
export DB_URL=jdbc:postgresql://localhost:5432/core
export DB_USER=core
export DB_PASS=core
export JWT_SECRET=mi-super-secreto-de-produccion-muy-seguro

./gradlew bootRun
```

#### En desarrollo (Windows)

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/core
set DB_USER=core
set DB_PASS=core
set JWT_SECRET=mi-super-secreto-de-produccion-muy-seguro

gradlew.bat bootRun
```

#### Con archivo .env (No incluido por seguridad)

Crea un archivo `.env` (NO lo subas a git):

```bash
DB_URL=jdbc:postgresql://localhost:5432/core
DB_USER=core
DB_PASS=core
JWT_SECRET=mi-super-secreto-de-produccion-muy-seguro
JWT_ISSUER=my-api
CORS_ALLOWED_ORIGINS=http://localhost:3000,https://mi-frontend.com
```

Cárgalo antes de correr:

```bash
export $(cat .env | xargs)
./gradlew bootRun
```

---

## 🗄️ Configuración de Base de Datos

### PostgreSQL

```yaml
# src/main/resources/application.yml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/core}
    username: ${DB_USER:core}
    password: ${DB_PASS:core}
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: validate  # NO modifica la BD, solo valida
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    show-sql: false
  
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
```

### Opciones de `ddl-auto`

| Valor | Descripción | Uso |
|-------|-------------|-----|
| `validate` | Solo valida el esquema ✅ | **Producción y desarrollo** |
| `update` | Actualiza el esquema (peligroso) ⚠️ | No recomendado |
| `create` | Crea el esquema desde cero ❌ | Solo testing |
| `create-drop` | Crea y elimina al finalizar ❌ | Solo testing |
| `none` | No hace nada ❌ | Solo si no usas Hibernate |

**⚠️ Recomendación:** Usa siempre `validate` y gestiona cambios con **Flyway**.

### Migraciones con Flyway

Las migraciones se ubican en: `src/main/resources/db/migration/`

Formato del nombre: `V{version}__{descripcion}.sql`

Ejemplos:
- `V1__create_users_table.sql`
- `V2__add_email_index.sql`
- `V3__create_roles_table.sql`

---

## 🔐 Configuración de Seguridad JWT

### Configuración Básica

```yaml
# src/main/resources/application.yml
app:
  security:
    jwt:
      issuer: ${JWT_ISSUER:core-api}
      accessTtlMin: ${JWT_ACCESS_TTL_MIN:15}
      refreshTtlDays: ${JWT_REFRESH_TTL_DAYS:30}
      secret: ${JWT_SECRET:change-me-change-me-change-me-change-me}
```

### Variables JWT

| Variable | Descripción | Recomendación |
|----------|-------------|---------------|
| `JWT_SECRET` | Clave secreta para firmar tokens | **Min 32 caracteres, usa generador seguro** |
| `JWT_ISSUER` | Identificador del emisor | Nombre de tu API |
| `JWT_ACCESS_TTL_MIN` | TTL del access token en minutos | 15-30 minutos |
| `JWT_REFRESH_TTL_DAYS` | TTL del refresh token en días | 7-30 días |

### Generar un JWT_SECRET Seguro

```bash
# macOS/Linux
openssl rand -base64 32

# Node.js
node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"

# Python
python3 -c "import secrets; print(secrets.token_urlsafe(32))"
```

### Ejemplo de JWT_SECRET Producción

```bash
export JWT_SECRET="8f7a9d2e4c6b1f3a5e8d9c7b4a2f1e3d6c9b8a7f4e2d1c9b8a7f6e5d4c3b2a1"
```

**⚠️ NUNCA** subas el `JWT_SECRET` a git o lo hardcodees en el código.

### Duración de Tokens Recomendada

| Entorno | Access Token | Refresh Token |
|---------|--------------|---------------|
| **Desarrollo** | 60 min | 30 días |
| **Staging** | 30 min | 14 días |
| **Producción** | 15 min | 7 días |
| **Alta Seguridad** | 5 min | 1 día |

---

## 🌐 Configuración de CORS

### Configuración Básica

```yaml
# src/main/resources/application.yml
app:
  cors:
    allowedOrigins: ${CORS_ALLOWED_ORIGINS:http://localhost:3000}
```

### Múltiples Orígenes

```bash
export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:19006,https://mi-app.com"
```

### Configuración Avanzada

Edita `src/main/java/com/mx/core/interfaces/config/CorsConfig.java`:

```java
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowedOrigins}") String allowedOrigins
    ) {
        CorsConfiguration cfg = new CorsConfiguration();
        
        // Orígenes permitidos
        cfg.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        
        // Métodos permitidos
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Headers permitidos
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Correlation-Id"));
        
        // Headers expuestos al cliente
        cfg.setExposedHeaders(List.of("X-Correlation-Id"));
        
        // Permitir credenciales (cookies, auth headers)
        cfg.setAllowCredentials(true);
        
        // Cache de preflight
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
```

---

## 📝 Configuración de Logging

### Niveles de Log por Entorno

#### Desarrollo (`application-dev.yml`)

```yaml
logging:
  level:
    root: INFO
    com.mx.core: DEBUG
    com.mx.core.interfaces.security: DEBUG
    org.springframework.web: DEBUG
    org.springframework.security: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

#### Producción (`application.yml`)

```yaml
logging:
  level:
    root: INFO
    com.mx.core: INFO
    org.springframework.web: WARN
    org.springframework.security: INFO
    org.hibernate.SQL: INFO
```

### Configuración de Logback

Archivo: `src/main/resources/logback-spring.xml`

```xml
<configuration>
    <!-- Console Appender con Contexto -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - 
                [correlationId=%X{correlationId:-N/A}] 
                [requestId=%X{requestId:-N/A}] 
                [userId=%X{userId:-anonymous}] 
                [%X{method:-} %X{path:-}] - 
                %msg%n
            </pattern>
        </encoder>
    </appender>

    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/core-backend.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/core-backend-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
            <totalSizeCap>1GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

### Contexto MDC Automático

El proyecto inyecta automáticamente en los logs:

| Campo | Descripción | Ejemplo |
|-------|-------------|---------|
| `correlationId` | ID de correlación entre servicios | `abc-123-def` |
| `requestId` | ID único del request | `req-456-ghi` |
| `userId` | Email del usuario autenticado | `user@example.com` |
| `method` | Método HTTP | `POST` |
| `path` | Path del endpoint | `/api/v1/users` |

---

## 🌱 Configuración de Seeds

### Habilitar/Deshabilitar Seeds

```yaml
# src/main/resources/application-dev.yml
app:
  seed:
    enabled: ${SEED_ENABLED:true}
    adminEmail: ${SEED_ADMIN_EMAIL:admin@local.dev}
    adminPassword: ${SEED_ADMIN_PASSWORD:Admin12345!}
    adminFirstName: ${SEED_ADMIN_FIRSTNAME:Admin}
    adminLastName: ${SEED_ADMIN_LASTNAME:Local}
```

### Variables de Seeds

| Variable | Descripción | Valor por Defecto |
|----------|-------------|-------------------|
| `SEED_ENABLED` | Habilitar seeds automáticos | `true` |
| `SEED_ADMIN_EMAIL` | Email del admin inicial | `admin@local.dev` |
| `SEED_ADMIN_PASSWORD` | Contraseña del admin inicial | `Admin12345!` |
| `SEED_ADMIN_FIRSTNAME` | Nombre del admin | `Admin` |
| `SEED_ADMIN_LASTNAME` | Apellido del admin | `Local` |

### Deshabilitar Seeds en Producción

```bash
export SEED_ENABLED=false
```

O simplemente **NO uses el perfil `dev`** en producción.

---

## 🚦 Configuración de Rate Limiting

El rate limiting está hardcodeado en:
`src/main/java/com/mx/core/infrastructure/ratelimit/RateLimitFilter.java`

### Límites por Defecto

| Endpoint | Límite | Ventana de Tiempo |
|----------|--------|-------------------|
| **Global** | 1000 requests | 1 hora |
| **/api/v1/auth/login** | 5 requests | 1 hora |

### Personalizar Rate Limiting

Edita el filtro:

```java
@Component
@Order(3)
public class RateLimitFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) {
        String path = request.getRequestURI();
        String ip = getClientIp(request);

        // Límite estricto para login
        if (path.equals("/api/v1/auth/login")) {
            Bandwidth limit = Bandwidth.classic(
                5,  // 5 requests
                Refill.intervally(5, Duration.ofHours(1))  // por hora
            );
            // ... verificación
        }

        // Límite global
        Bandwidth globalLimit = Bandwidth.classic(
            1000,  // 1000 requests
            Refill.intervally(1000, Duration.ofHours(1))  // por hora
        );
        // ... verificación
    }
}
```

---

## 🏥 Configuración de Actuator

### Endpoints Expuestos

```yaml
# src/main/resources/application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      probes:
        enabled: true
      show-details: when-authorized
```

### Endpoints Disponibles

| Endpoint | Descripción | Público |
|----------|-------------|---------|
| `/actuator/health` | Estado de salud de la app | ✅ |
| `/actuator/info` | Información de la app | ✅ |
| `/actuator/metrics` | Métricas de la app | ❌ |
| `/actuator/prometheus` | Métricas formato Prometheus | ❌ |

### Proteger Actuator en Producción

Edita `SecurityFilterChainConfig.java`:

```java
http
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/health").permitAll()
        .requestMatchers("/actuator/**").hasRole("ADMIN")  // Solo ADMIN
        // ...
    );
```

---

## 🎭 Perfiles de Spring

### Perfiles Disponibles

| Perfil | Uso | Características |
|--------|-----|----------------|
| `dev` | Desarrollo local | Seeds automáticos, logs DEBUG, SQL visible |
| `prod` | Producción | Logs INFO, JSON logging, sin seeds |

### Activar un Perfil

#### Durante desarrollo

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

#### Al correr JAR

```bash
java -jar core-backend.jar --spring.profiles.active=prod
```

#### Con variable de entorno

```bash
export SPRING_PROFILES_ACTIVE=prod
./gradlew bootRun
```

### Crear un Perfil Personalizado

1. Crea `src/main/resources/application-staging.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://staging-db:5432/core

app:
  security:
    jwt:
      accessTtlMin: 30
      refreshTtlDays: 14

logging:
  level:
    root: INFO
    com.mx.core: DEBUG
```

2. Actívalo:

```bash
./gradlew bootRun --args='--spring.profiles.active=staging'
```

---

## 📦 Ejemplos de Configuración

### Desarrollo Local

```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/core
    username: core
    password: core

app:
  security:
    jwt:
      accessTtlMin: 60
      refreshTtlDays: 30
      secret: dev-secret-not-secure-change-in-prod
  
  cors:
    allowedOrigins: http://localhost:3000,http://localhost:19006
  
  seed:
    enabled: true
    adminEmail: admin@local.dev
    adminPassword: Admin12345!

logging:
  level:
    com.mx.core: DEBUG
```

### Staging

```yaml
# application-staging.yml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASS}

app:
  security:
    jwt:
      accessTtlMin: 30
      refreshTtlDays: 14
      secret: ${JWT_SECRET}
  
  cors:
    allowedOrigins: ${CORS_ALLOWED_ORIGINS}
  
  seed:
    enabled: false

logging:
  level:
    root: INFO
    com.mx.core: DEBUG
```

### Producción

```yaml
# application-prod.yml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASS}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5

app:
  security:
    jwt:
      accessTtlMin: 15
      refreshTtlDays: 7
      secret: ${JWT_SECRET}
      issuer: ${JWT_ISSUER}
  
  cors:
    allowedOrigins: ${CORS_ALLOWED_ORIGINS}
  
  seed:
    enabled: false

logging:
  level:
    root: WARN
    com.mx.core: INFO

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  endpoint:
    health:
      show-details: never
```

---

## 🔒 Checklist de Seguridad para Producción

Antes de desplegar a producción:

- [ ] ✅ Cambiar `JWT_SECRET` a un valor seguro de 32+ caracteres
- [ ] ✅ Usar variables de entorno para credenciales (no hardcodear)
- [ ] ✅ Deshabilitar seeds (`app.seed.enabled=false`)
- [ ] ✅ Configurar `CORS_ALLOWED_ORIGINS` solo con dominios reales
- [ ] ✅ Usar perfil `prod` o crear uno específico
- [ ] ✅ Reducir TTL de tokens JWT (15 min access, 7 días refresh)
- [ ] ✅ Configurar logs en nivel INFO o WARN
- [ ] ✅ Proteger endpoints de Actuator
- [ ] ✅ Usar HTTPS (TLS/SSL)
- [ ] ✅ Configurar conexión segura a BD
- [ ] ✅ Revisar y ajustar Rate Limiting
- [ ] ✅ Habilitar auditoría de cambios críticos

---

## 📖 Referencias

- [Spring Boot Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html)
- [Flyway Migrations](https://flywaydb.org/documentation/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)

---

**¿Dudas? Revisa la [documentación principal](README.md) o crea un issue.**
