# 🚀 Core Backend - Base Project

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Architecture](https://img.shields.io/badge/Architecture-Hexagonal-blueviolet.svg)](ARCHITECTURE_REVIEW.md)
[![Coverage](https://img.shields.io/badge/Coverage->90%25-success.svg)](TESTING.md)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker)](Dockerfile)
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=github-actions)](/.github/workflows/ci-cd.yml)

**Core Backend** es un proyecto base flexible y listo para producción que implementa las mejores prácticas de arquitectura hexagonal, seguridad JWT, RBAC, observabilidad y rate limiting.

Diseñado para iniciar rápidamente cualquier proyecto backend con una base sólida y escalable.

---

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura](#-arquitectura)
- [Inicio Rápido](#-inicio-rápido)
- [Cliente API - Bruno](#-cliente-api---bruno)
- [Documentación](#-documentación)
- [Configuración](#-configuración)
- [Testing](#-testing)
- [Seguridad](#-seguridad)
- [Observabilidad](#-observabilidad)
- [Licencia](#-licencia)

---

## ✨ Características

### 🏗️ Arquitectura & Diseño
- ✅ **Arquitectura Hexagonal** perfectamente implementada (⭐⭐⭐⭐⭐)
- ✅ Separación clara de capas: Domain, Application, Infrastructure, Interfaces
- ✅ Principios SOLID y Clean Code
- ✅ Inyección de dependencias por constructor
- ✅ Inmutabilidad donde es apropiado (records, value objects)
- ✅ **Versionado Semántico de API** con política de deprecación
- ✅ **Paginación y Filtrado Estandarizado** con DTOs reutilizables

### 🔐 Seguridad
- ✅ **JWT Authentication** (Access + Refresh tokens)
- ✅ **RBAC** (Role-Based Access Control) con permisos granulares
- ✅ Password hashing con BCrypt
- ✅ CORS configurable
- ✅ Rate Limiting con Bucket4j
- ✅ Filtros de seguridad ordenados correctamente
- ✅ Gestión de sesiones por dispositivo con auditoría

### 📊 Observabilidad
- ✅ **Structured Logging** con MDC (requestId, userId, correlationId)
- ✅ Request/Response logging automático
- ✅ Correlation ID tracking entre servicios
- ✅ Actuator endpoints (health, metrics, prometheus)
- ✅ Perfiles de logging (dev/prod)

### 🗄️ Persistencia & Rendimiento
- ✅ PostgreSQL con JPA/Hibernate
- ✅ Flyway para migraciones de BD
- ✅ Mappers automáticos (MapStruct)
- ✅ Paginación implementada
- ✅ Búsqueda con filtros
- ✅ **Caché en memoria con Caffeine** (roles, permisos, configuraciones)
- ✅ Estrategia de invalidación automática

### 🧪 Testing
- ✅ Tests unitarios (JUnit 5 + Mockito)
- ✅ Tests BDD con Cucumber
- ✅ Cobertura de código >90% (Jacoco)
- ✅ Tests de integración
- ✅ Scripts de validación automatizados

### 📚 Documentación
- ✅ OpenAPI/Swagger UI integrado
- ✅ Documentación de arquitectura
- ✅ Guías de RBAC y Roles
- ✅ JavaDoc en componentes clave

---

## 🛠️ Stack Tecnológico

| Tecnología | Versión | Uso |
|-----------|---------|-----|
| **Java** | 21 | Lenguaje base |
| **Spring Boot** | 4.0.2 | Framework principal |
| **Spring Security** | 6.x | Autenticación y autorización |
| **Spring Data JPA** | - | Persistencia |
| **PostgreSQL** | 16 | Base de datos |
| **Flyway** | - | Migraciones de BD |
| **JWT (JJWT)** | 0.12.6 | JSON Web Tokens |
| **MapStruct** | 1.6.3 | Mapeo de objetos |
| **Bucket4j** | 8.10.1 | Rate Limiting |
| **Lombok** | - | Reducción de boilerplate |
| **SpringDoc OpenAPI** | 2.8.4 | Documentación API |
| **JUnit 5** | - | Testing unitario |
| **Cucumber** | 7.18.1 | Testing BDD |
| **Jacoco** | 0.8.12 | Cobertura de código |
| **Caffeine** | 3.1.8 | Caché en memoria |
| **Gradle** | 9.3 | Build tool |
| **Docker** | - | Containerización |
| **GitHub Actions** | - | **CI/CD Pipeline automatizado** |

---

## 🏛️ Arquitectura

Este proyecto sigue **Arquitectura Hexagonal (Ports & Adapters)** con una separación perfecta de capas:

```
src/main/java/com/mx/core/
├── domain/              # 🎯 CAPA DE DOMINIO (Núcleo)
│   └── model/           # Entidades de negocio (User, Role, RefreshToken)
│
├── application/         # 📋 CAPA DE APLICACIÓN
│   ├── port/
│   │   ├── in/         # Puertos de entrada (Use Cases)
│   │   └── out/        # Puertos de salida (Interfaces repositorios)
│   └── service/        # Implementaciones de Use Cases
│
├── infrastructure/      # 🔌 ADAPTADORES DE SALIDA
│   ├── persistence/    # Adaptadores de BD (JPA)
│   ├── security/       # Implementaciones de seguridad
│   ├── observability/  # Filtros de logging y correlación
│   ├── ratelimit/      # Rate limiting
│   └── config/         # Configuración de frameworks
│
└── interfaces/          # 🌐 ADAPTADORES DE ENTRADA
    ├── rest/           # Controllers REST y DTOs
    ├── security/       # Filtros JWT
    ├── exception/      # Manejadores de excepciones
    ├── config/         # Configuración web (CORS, OpenAPI)
    └── bootstrap/      # Inicialización (seeds)
```

### Flujo de Datos

```
HTTP Request → Controllers (interfaces) 
    → Use Cases (application) 
        → Domain Logic (domain)
            → Repository Ports (application/port/out)
                → Repository Adapters (infrastructure)
                    → JPA (infrastructure)
                        → PostgreSQL
```

📖 **Ver detalles completos:** [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md)

---

## 🚀 Inicio Rápido

### Prerrequisitos

- Java 21+ (JDK)
- Docker & Docker Compose (para PostgreSQL)
- Gradle (incluido con wrapper)

### Opción 1: Con Docker (Recomendado) 🐳

La forma más rápida de iniciar todo el stack:

```bash
# Construir imagen y levantar servicios
./docker.sh build
./docker.sh run-all

# Ver logs
./docker.sh logs

# Ver estado
./docker.sh status
```

La aplicación estará disponible en: `http://localhost:8080`

Ver todos los comandos disponibles:
```bash
./docker.sh help
```

📖 **Documentación completa:** [docs/DOCKER_CI_CD.md](docs/DOCKER_CI_CD.md)

### Opción 2: Desarrollo Local

### 1. Clonar el Repositorio

```bash
git clone <repository-url>
cd core-backend
```

### 2. Iniciar PostgreSQL

```bash
docker-compose up -d postgres
```

### 3. Configurar Variables de Entorno (opcional)

```bash
# Copiar el template de variables de entorno
cp .env.example .env

# Editar valores según tu entorno
# Valores por defecto en application.yml funcionan para desarrollo
export DB_URL=jdbc:postgresql://localhost:5432/core
export DB_USER=core
export DB_PASS=core
export JWT_SECRET=your-super-secret-key-here-min-32-chars
```

📝 **Nota:** Para producción, revisa [.env.example](.env.example) y [CONFIGURATION.md](CONFIGURATION.md)

### 4. Ejecutar la Aplicación

```bash
./gradlew bootRun
```

La aplicación estará disponible en: `http://localhost:8080`

### 5. Acceder a Swagger UI

```
http://localhost:8080/swagger-ui.html
```

### 6. Usuario de Prueba (perfil `dev`)

El seed automático crea un usuario administrador:

```json
{
  "email": "admin@local.dev",
  "password": "Admin12345!"
}
```

### 7. Hacer Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@local.dev",
    "password": "Admin12345!"
  }'
```

Respuesta:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
  "expiresIn": 900
}
```

📖 **Ver guía completa:** [docs/QUICKSTART.md](docs/QUICKSTART.md)

---

## 🧪 Cliente API - Bruno

Incluye una colección completa de **Bruno** para probar todos los endpoints del API.

### Instalar Bruno

```bash
# macOS
brew install bruno

# O descargar de: https://www.usebruno.com/downloads
```

### Usar la Colección

1. Abrir Bruno
2. Click en "Open Collection"
3. Seleccionar carpeta `bruno/`
4. Seleccionar entorno "Local"
5. Ejecutar "Login Admin" (guarda el token automáticamente)
6. ¡Listo! Ya puedes probar todos los endpoints

### Colecciones Incluidas

```
bruno/
├── 00 - Versioning/      # API versioning examples
├── 01 - Pagination Examples/  # Paginación, sorting y filtrado
├── 02 - Health/         # Health checks
├── 03 - Auth/           # Login, logout, refresh
├── 04 - Users/          # CRUD de usuarios
├── 05 - Roles/          # CRUD de roles
├── 06 - Sessions/       # Gestión de sesiones
└── 07 - Audit/          # Consulta de auditoría
```

**35+ requests** con:
- ✅ Variables de entorno (tokens automáticos)
- ✅ Scripts de tests incluidos
- ✅ Documentación en cada request
- ✅ Ejemplos de uso
- ✅ Usuarios precargados (admin, test user)
- ✅ Ejemplos de versionado de API
- ✅ Ejemplos de paginación y filtrado

📖 **Ver guía completa:** [bruno/README.md](bruno/README.md)

---

## 📚 Documentación

Toda la documentación está organizada en la carpeta [docs/](docs/):

| Documento | Descripción |
|-----------|-------------|
| [📑 docs/README.md](docs/README.md) | **Índice completo de toda la documentación** |
| [🚀 docs/QUICKSTART.md](docs/QUICKSTART.md) | Guía de inicio rápido con ejemplos |
| [⚙️ docs/CONFIGURATION.md](docs/CONFIGURATION.md) | Todas las variables de configuración |
| [🧪 docs/TESTING.md](docs/TESTING.md) | Guía de testing y cobertura |
| [🏛️ docs/ARCHITECTURE_REVIEW.md](docs/ARCHITECTURE_REVIEW.md) | Análisis completo de arquitectura hexagonal |
| [🔐 docs/RBAC_DOCUMENTATION.md](docs/RBAC_DOCUMENTATION.md) | Sistema de control de acceso basado en roles |
| [👥 docs/ROLE_CRUD_DOCUMENTATION.md](docs/ROLE_CRUD_DOCUMENTATION.md) | Gestión de roles y permisos |
| [📊 docs/OBSERVABILITY.md](docs/OBSERVABILITY.md) | Logging, métricas y monitoreo |
| [📋 docs/AUDIT_DOCUMENTATION.md](docs/AUDIT_DOCUMENTATION.md) | Sistema de auditoría |
| [🔄 docs/API_VERSIONING.md](docs/API_VERSIONING.md) | **Versionado semántico y deprecación de API** |
| [📄 docs/PAGINATION_AND_FILTERING.md](docs/PAGINATION_AND_FILTERING.md) | **Paginación, sorting y filtrado estandarizado** |
| [⚡ docs/CACHE_STRATEGY.md](docs/CACHE_STRATEGY.md) | **Estrategia de caché en memoria con Caffeine** |
| [🐳 docs/CI_CD_PIPELINE.md](docs/CI_CD_PIPELINE.md) | **Pipeline CI/CD con GitHub Actions y Docker** |
| [🐳 docs/DOCKER_CI_CD.md](docs/DOCKER_CI_CD.md) | **Docker y CI/CD con GitHub Actions** |
| [🔍 docs/VALIDACION_LOGGING.md](docs/VALIDACION_LOGGING.md) | Validación del sistema de logging |
| [🎯 docs/FINALIZACION_V1.0.0.md](docs/FINALIZACION_V1.0.0.md) | Release notes v1.0.0 |

**Colección de API:** [bruno/](bruno/) - Prueba el API con Bruno

---

## ⚙️ Configuración

### Variables de Entorno Principales

| Variable | Descripción | Valor por Defecto |
|----------|-------------|-------------------|
| `DB_URL` | URL de PostgreSQL | `jdbc:postgresql://localhost:5432/core` |
| `DB_USER` | Usuario de BD | `core` |
| `DB_PASS` | Contraseña de BD | `core` |
| `JWT_SECRET` | Secreto para firmar JWT | `change-me-change-me-change-me-change-me` |
| `JWT_ISSUER` | Emisor de tokens | `core-api` |
| `JWT_ACCESS_TTL_MIN` | TTL de access token (min) | `15` |
| `JWT_REFRESH_TTL_DAYS` | TTL de refresh token (días) | `30` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos | `http://localhost:3000` |

### Perfiles de Spring

- **`dev`**: Desarrollo local con seeds automáticos y logging debug
- **`prod`**: Producción con logging JSON y validaciones estrictas

```bash
# Ejecutar con perfil específico
./gradlew bootRun --args='--spring.profiles.active=prod'
```

📖 **Ver configuración completa:** [docs/CONFIGURATION.md](docs/CONFIGURATION.md)

---

## 🐳 CI/CD y Docker

### Pipeline Automatizado

El proyecto incluye un **pipeline completo de CI/CD** con GitHub Actions:

```yaml
✅ Tests automáticos (JUnit + Cucumber)
✅ Compilación con Gradle
✅ Construcción de imagen Docker multi-arquitectura (amd64/arm64)
✅ Publicación en GitHub Container Registry (GHCR)
✅ Tags semánticos automáticos
✅ Despliegue a staging/production
```

### Uso del Pipeline

**Trigger automático en:**
- Push a `main` o `develop`
- Pull Requests
- Creación de tags (releases)

**Script helper incluido:**
```bash
# Simular pipeline completo localmente
./ci-cd.sh simulate-ci

# Crear release y disparar pipeline
./ci-cd.sh release 1.0.1

# Ver workflows en GitHub
./ci-cd.sh workflows

# Ver ayuda
./ci-cd.sh help
```

### Construcción de Imagen Docker

```bash
# Build local
docker build -t core-backend:latest .

# Run local
docker run -p 8080:8080 --env-file .env core-backend:latest

# Con docker-compose
docker-compose up
```

### Pull desde GitHub Container Registry

```bash
# Última versión
docker pull ghcr.io/<owner>/core-backend:latest

# Versión específica
docker pull ghcr.io/<owner>/core-backend:1.0.0
```

### Tags Generados Automáticamente

Para cada release (ej: `v1.2.3`):
- `1.2.3` - Versión exacta
- `1.2` - Minor version
- `1` - Major version
- `latest` - Última versión estable
- `main-<sha>` - Commit específico

📖 **Ver guía completa:** [docs/CI_CD_PIPELINE.md](docs/CI_CD_PIPELINE.md)

---

## 🧪 Testing

### Ejecutar Tests

```bash
# Todos los tests
./gradlew test

# Solo tests unitarios
./gradlew test --tests '*Test'

# Solo tests BDD
./gradlew test --tests '*CucumberTest'

# Con reporte de cobertura
./gradlew test jacocoTestReport
```

### Cobertura de Código

```bash
# Generar reporte HTML
./gradlew jacocoTestReport

# Ver reporte
open build/reports/jacoco/test/html/index.html
```

**Meta de cobertura:** 90% (configurado en Jacoco)

### Tests BDD con Cucumber

```bash
# Ver reporte Cucumber
open build/reports/cucumber/cucumber-report.html
```

📖 **Ver guía completa:** [docs/TESTING.md](docs/TESTING.md)

---

## 🔐 Seguridad

### Autenticación JWT

1. **Login** → Obtén `accessToken` y `refreshToken`
2. **Uso** → Envía `Authorization: Bearer <accessToken>` en cada request
3. **Refresh** → Usa `refreshToken` para obtener nuevos tokens
4. **Logout** → Revoca el `refreshToken`

### Control de Acceso (RBAC)

El sistema implementa RBAC con:

- **Roles**: Grupos de permisos (ej: ADMIN, USER)
- **Permisos**: Acciones específicas (ej: `users.write`, `roles.read`)
- **Anotaciones**: `@PreAuthorize("hasRole('ADMIN')")`

#### Ejemplo de Permisos

```java
@PreAuthorize("hasRole('ADMIN')")
@PostMapping
public ResponseEntity<UserDetailResponse> createUser(@RequestBody CreateUserRequest request) {
    // Solo usuarios con rol ADMIN pueden crear usuarios
}
```

#### Roles por Defecto

| Rol | Permisos |
|-----|----------|
| **ADMIN** | `users.read`, `users.write`, `roles.read`, `roles.write` |
| **USER** | `users.read` |

📖 **Ver guía completa:** [docs/RBAC_DOCUMENTATION.md](docs/RBAC_DOCUMENTATION.md)

### Rate Limiting

Limita las peticiones por IP:

- **Global**: 1000 peticiones / hora
- **Login**: 5 intentos / hora

---

## 📊 Observabilidad

### Logging Estructurado

Todos los logs incluyen contexto automático:

```json
{
  "timestamp": "2026-02-13T10:30:45.123Z",
  "level": "INFO",
  "logger": "com.mx.core.interfaces.rest.controller.AuthController",
  "message": "User logged in successfully",
  "correlationId": "abc-123-def",
  "requestId": "req-456-ghi",
  "userId": "user@example.com",
  "method": "POST",
  "path": "/api/v1/auth/login"
}
```

### Actuator Endpoints

```bash
# Health check
curl http://localhost:8080/actuator/health

# Métricas Prometheus
curl http://localhost:8080/actuator/prometheus
```

📖 **Ver guía completa:** [docs/OBSERVABILITY.md](docs/OBSERVABILITY.md)

---

## 📁 Estructura del Proyecto

```
core-backend/
├── src/
│   ├── main/
│   │   ├── java/com/mx/core/
│   │   │   ├── domain/              # Lógica de negocio pura
│   │   │   ├── application/         # Casos de uso
│   │   │   ├── infrastructure/      # Adaptadores de salida
│   │   │   └── interfaces/          # Adaptadores de entrada
│   │   └── resources/
│   │       ├── application.yml      # Configuración principal
│   │       ├── application-dev.yml  # Configuración dev
│   │       ├── logback-spring.xml   # Configuración logging
│   │       └── db/migration/        # Migraciones Flyway
│   └── test/
│       ├── java/                    # Tests unitarios y BDD
│       └── resources/features/      # Features Cucumber
├── build.gradle                     # Configuración Gradle
├── docker-compose.yml               # PostgreSQL local
├── ARCHITECTURE_REVIEW.md           # Documentación arquitectura
├── RBAC_DOCUMENTATION.md            # Documentación RBAC
├── OBSERVABILITY.md                 # Documentación observabilidad
└── README.md                        # Este archivo
```

---

## 🔄 Flujo de Request Completo

```
1. HTTP Request
   ↓
2. CorrelationIdFilter (genera correlationId)
   ↓
3. RequestLoggingFilter (loguea entrada)
   ↓
4. RateLimitFilter (verifica límites)
   ↓
5. JwtAuthenticationFilter (valida token)
   ↓
6. Spring Security (verifica roles)
   ↓
7. Controller (interfaces)
   ↓
8. Mapper (DTO → Command)
   ↓
9. Use Case (application)
   ↓
10. Domain Logic
   ↓
11. Repository Port
   ↓
12. Repository Adapter (infrastructure)
   ↓
13. JPA Entity
   ↓
14. PostgreSQL
   ↓
15. Response (reversa del flujo)
```

---

## 🚀 Próximos Pasos

Después de tener el proyecto corriendo:

1. **Personaliza el dominio**: Modifica `domain/model/` según tu negocio
2. **Agrega use cases**: Implementa nuevos casos de uso en `application/service/`
3. **Crea endpoints**: Agrega controllers en `interfaces/rest/controller/`
4. **Configura permisos**: Define roles y permisos personalizados
5. **Integra servicios externos**: Crea adaptadores en `infrastructure/`

---

## 🤝 Contribución

Este es un proyecto base. Siéntete libre de:

- Reportar bugs
- Sugerir mejoras
- Hacer fork y personalizar

---

## 📄 Licencia

Este proyecto está bajo la licencia MIT. Ver `LICENSE` para más detalles.

---

## 🙏 Créditos

Desarrollado con ❤️ siguiendo:

- ✅ Arquitectura Hexagonal (Alistair Cockburn)
- ✅ Clean Architecture (Robert C. Martin)
- ✅ Domain-Driven Design (Eric Evans)
- ✅ SOLID Principles
- ✅ Spring Boot Best Practices

---

## 📞 Soporte

¿Dudas o problemas?

1. Revisa la [documentación](#-documentación)
2. Busca en issues existentes
3. Crea un nuevo issue

---

**¡Happy Coding! 🚀**
