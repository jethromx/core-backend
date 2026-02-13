# 📁 Estructura del Proyecto - Core Backend v1.0.0

Organización completa del proyecto con toda la documentación y herramientas.

```
core-backend/
│
├── 📚 docs/                                  # 📚 TODA LA DOCUMENTACIÓN
│   ├── README.md                            # Índice completo de documentación
│   ├── QUICKSTART.md                        # Guía de inicio rápido
│   ├── CONFIGURATION.md                     # Configuración completa
│   ├── TESTING.md                           # Guía de testing
│   ├── ARCHITECTURE_REVIEW.md               # Análisis de arquitectura
│   ├── RBAC_DOCUMENTATION.md                # Control de acceso basado en roles
│   ├── ROLE_CRUD_DOCUMENTATION.md           # API de gestión de roles
│   ├── USERS_CRUD_API.md                    # API de gestión de usuarios
│   ├── AUDIT_DOCUMENTATION.md               # Sistema de auditoría
│   ├── SESSION_ENTERPRISE_STATUS.md         # Gestión de sesiones
│   ├── OBSERVABILITY.md                     # Logging, métricas y monitoreo
│   ├── VALIDACION_LOGGING.md                # Validación del sistema de logging
│   ├── FLYWAY.md                            # Migraciones de base de datos
│   ├── FINALIZACION_V1.0.0.md              # Release notes v1.0.0
│   ├── MEJORAS_FINALES_V1.0.0.md           # Mejoras aplicadas v1.0.0
│   └── CONTRIBUTING.md                      # Guía para contribuir
│
├── 🧪 bruno/                                # 🧪 CLIENTE API (Bruno)
│   ├── README.md                            # Guía de uso de Bruno
│   ├── bruno.json                           # Configuración del proyecto
│   ├── environments/                        # Entornos (Local, Production)
│   │   ├── Local.bru
│   │   └── Production.bru
│   ├── 01 - Health/                         # Health checks
│   │   ├── Health Check.bru
│   │   └── Health Check Detailed.bru
│   ├── 02 - Auth/                           # Autenticación (5 requests)
│   │   ├── Login Admin.bru
│   │   ├── Login Test User.bru
│   │   ├── Refresh Token.bru
│   │   ├── Logout.bru
│   │   └── Logout All Devices.bru
│   ├── 03 - Users/                          # Gestión de usuarios (5 requests)
│   │   ├── List Users.bru
│   │   ├── Get User by ID.bru
│   │   ├── Create User.bru
│   │   ├── Update User.bru
│   │   └── Delete User.bru
│   ├── 04 - Roles/                          # Gestión de roles (7 requests)
│   │   ├── List Roles.bru
│   │   ├── Get Role by ID.bru
│   │   ├── Create Role.bru
│   │   ├── Update Role.bru
│   │   ├── Delete Role.bru
│   │   ├── Assign Permission to Role.bru
│   │   └── Remove Permission from Role.bru
│   ├── 05 - Sessions/                       # Gestión de sesiones (3 requests)
│   │   ├── List My Sessions.bru
│   │   ├── Get Session by ID.bru
│   │   └── Revoke Session.bru
│   └── 06 - Audit/                          # Auditoría (2 requests)
│       ├── List Audit Events.bru
│       └── Get Audit Event by ID.bru
│
├── 💻 src/                                  # 💻 CÓDIGO FUENTE
│   ├── main/
│   │   ├── java/com/mx/core/
│   │   │   ├── 🏛️ domain/                  # Capa de Dominio (Hexagonal)
│   │   │   │   ├── model/                   # Entidades de dominio
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Role.java
│   │   │   │   │   ├── Permission.java
│   │   │   │   │   ├── RefreshToken.java
│   │   │   │   │   ├── AuditEvent.java
│   │   │   │   │   └── Session.java
│   │   │   │   └── exception/               # Excepciones de dominio
│   │   │   │       ├── UserNotFoundException.java
│   │   │   │       ├── InvalidCredentialsException.java
│   │   │   │       └── ...
│   │   │   │
│   │   │   ├── 🎯 application/              # Capa de Aplicación (Casos de Uso)
│   │   │   │   ├── port/                    # Puertos (interfaces)
│   │   │   │   │   ├── in/                  # Puertos de entrada (use cases)
│   │   │   │   │   │   ├── AuthUseCase.java
│   │   │   │   │   │   ├── UserUseCase.java
│   │   │   │   │   │   ├── RoleUseCase.java
│   │   │   │   │   │   └── ...
│   │   │   │   │   └── out/                 # Puertos de salida (repositories)
│   │   │   │   │       ├── UserRepository.java
│   │   │   │   │       ├── RoleRepository.java
│   │   │   │   │       └── ...
│   │   │   │   └── service/                 # Servicios de aplicación (implementación use cases)
│   │   │   │       ├── auth/
│   │   │   │       │   ├── AuthService.java
│   │   │   │       │   ├── jwt/
│   │   │   │       │   │   ├── JwtTokenProvider.java
│   │   │   │       │   │   └── JwtTokenValidator.java
│   │   │   │       │   └── RefreshTokenService.java
│   │   │   │       ├── user/
│   │   │   │       │   └── UserService.java
│   │   │   │       ├── role/
│   │   │   │       │   └── RoleService.java
│   │   │   │       ├── audit/
│   │   │   │       │   └── AuditService.java
│   │   │   │       └── metrics/
│   │   │   │           └── MetricsService.java
│   │   │   │
│   │   │   ├── 🏗️ infrastructure/          # Capa de Infraestructura (Adaptadores)
│   │   │   │   ├── persistence/             # Persistencia (JPA)
│   │   │   │   │   ├── entity/              # Entidades JPA
│   │   │   │   │   │   ├── UserEntity.java
│   │   │   │   │   │   ├── RoleEntity.java
│   │   │   │   │   │   └── ...
│   │   │   │   │   ├── repository/          # Repositorios JPA
│   │   │   │   │   │   ├── JpaUserRepository.java
│   │   │   │   │   │   └── ...
│   │   │   │   │   ├── mapper/              # Mappers Entity ↔ Domain
│   │   │   │   │   │   ├── UserPersistenceMapper.java
│   │   │   │   │   │   └── ...
│   │   │   │   │   └── adapter/             # Implementación de puertos OUT
│   │   │   │   │       ├── UserRepositoryAdapter.java
│   │   │   │   │       └── ...
│   │   │   │   ├── config/                  # Configuración de Spring
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   ├── CorsConfig.java
│   │   │   │   │   ├── AsyncConfig.java
│   │   │   │   │   └── ...
│   │   │   │   └── observability/           # Observabilidad
│   │   │   │       ├── CorrelationIdFilter.java
│   │   │   │       ├── RequestLoggingFilter.java
│   │   │   │       └── RateLimitService.java
│   │   │   │
│   │   │   └── 🌐 interfaces/               # Capa de Interfaces (API REST)
│   │   │       ├── rest/
│   │   │       │   ├── controller/          # Controladores REST
│   │   │       │   │   ├── AuthController.java
│   │   │       │   │   ├── UserController.java
│   │   │       │   │   ├── RoleController.java
│   │   │       │   │   ├── SessionController.java
│   │   │       │   │   └── AuditController.java
│   │   │       │   ├── dto/                 # DTOs (request/response)
│   │   │       │   │   ├── request/
│   │   │       │   │   │   ├── LoginRequest.java
│   │   │       │   │   │   ├── CreateUserRequest.java
│   │   │       │   │   │   └── ...
│   │   │       │   │   └── response/
│   │   │       │   │       ├── LoginResponse.java
│   │   │       │   │       ├── UserResponse.java
│   │   │       │   │       └── ...
│   │   │       │   ├── mapper/              # Mappers DTO ↔ Domain
│   │   │       │   │   ├── UserRestMapper.java
│   │   │       │   │   └── ...
│   │   │       │   └── exception/           # Exception handlers
│   │   │       │       └── GlobalExceptionHandler.java
│   │   │       └── security/                # Filtros de seguridad
│   │   │           ├── JwtAuthenticationFilter.java
│   │   │           └── SecurityConfig.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml              # Configuración Spring Boot
│   │       ├── application-dev.yml          # Perfil desarrollo
│   │       ├── logback-spring.xml           # Configuración logging
│   │       └── db/migration/                # Migraciones Flyway
│   │           ├── V1__initial_schema.sql
│   │           ├── V2__seed_data.sql
│   │           └── ...
│   │
│   └── test/
│       ├── java/com/mx/core/
│       │   ├── application/service/         # Tests de servicios
│       │   │   ├── AuthServiceTest.java
│       │   │   ├── UserServiceTest.java
│       │   │   ├── RoleServiceTest.java
│       │   │   ├── MetricsServiceTest.java
│       │   │   └── RateLimitServiceTest.java
│       │   ├── infrastructure/              # Tests de infraestructura
│       │   │   └── observability/
│       │   │       └── CorrelationIdFilterTest.java
│       │   └── bdd/                         # Tests BDD (Cucumber)
│       │       └── CucumberTest.java
│       └── resources/
│           └── features/                    # Features de Cucumber
│               ├── autenticacion.feature
│               └── jwt.feature
│
├── 🐳 Docker/                               # 🐳 CONTENEDORES
│   ├── docker-compose.yml                   # PostgreSQL + pgAdmin
│   └── Dockerfile                           # (opcional) Dockerfile para la app
│
├── 📊 build/                                # 📊 ARTEFACTOS DE BUILD (generados)
│   ├── libs/                                # JAR compilado
│   ├── reports/                             # Reportes
│   │   ├── tests/                           # Reportes de tests
│   │   ├── jacoco/                          # Reportes de cobertura
│   │   └── cucumber/                        # Reportes Cucumber
│   └── classes/                             # Clases compiladas
│
├── 📝 Archivos Raíz
│   ├── README.md                            # ⭐ README principal del proyecto
│   ├── build.gradle                         # Configuración Gradle
│   ├── settings.gradle                      # Settings Gradle
│   ├── gradlew                              # Gradle wrapper (Linux/Mac)
│   ├── gradlew.bat                          # Gradle wrapper (Windows)
│   ├── docker-compose.yml                   # Docker Compose para PostgreSQL
│   ├── .gitignore                           # Archivos ignorados por Git
│   ├── .env.example                         # Ejemplo de variables de entorno
│   └── HELP.md                              # Ayuda de Spring Boot
│
└── 🔧 Scripts                               # 🔧 SCRIPTS DE UTILIDAD
    ├── quick_test.sh                        # Ejecutar tests rápidamente
    └── test_security_pipeline.sh            # Tests de seguridad

```

---

## 📊 Estadísticas del Proyecto

### Código Fuente
- **Clases de Dominio:** 6 (User, Role, Permission, RefreshToken, Session, AuditEvent)
- **Servicios:** 7 (Auth, User, Role, Audit, Metrics, RateLimitService, RefreshToken)
- **Controladores:** 5 (Auth, User, Role, Session, Audit)
- **Filtros:** 3 (JWT, CorrelationId, RequestLogging)
- **Migraciones:** 2+ (Flyway)

### Tests
- **Tests Totales:** 160+
- **Cobertura:** 62% (Instruction), 38% (Branch)
- **Tests BDD:** Cucumber features para autenticación y JWT
- **Nuevos Tests (v1.0.0):**
  - MetricsServiceTest (15 tests)
  - CorrelationIdFilterTest (4 tests)
  - RateLimitServiceTest (10 tests)

### Documentación
- **Documentos:** 16 archivos markdown en `docs/`
- **Líneas de documentación:** ~4,500+ líneas
- **Cobertura de temas:**
  - ✅ Arquitectura
  - ✅ APIs (CRUD Users, Roles, Audit)
  - ✅ Seguridad (RBAC, JWT)
  - ✅ Observabilidad (Logging, Metrics)
  - ✅ Testing
  - ✅ Configuración

### Cliente API (Bruno)
- **Colecciones:** 6 categorías
- **Requests:** 35+ endpoints
- **Entornos:** 2 (Local, Production)
- **Características:**
  - ✅ Variables automáticas (tokens)
  - ✅ Scripts de tests
  - ✅ Documentación inline
  - ✅ Ejemplos de uso

---

## 🎯 Navegación Rápida

### 🚀 Empezar a usar el proyecto
1. [README.md](../README.md) - Información general
2. [docs/QUICKSTART.md](../docs/QUICKSTART.md) - Guía de inicio rápido
3. [bruno/README.md](../bruno/README.md) - Probar el API con Bruno

### 📖 Entender la arquitectura
1. [docs/ARCHITECTURE_REVIEW.md](../docs/ARCHITECTURE_REVIEW.md) - Arquitectura hexagonal
2. `src/main/java/com/mx/core/domain/` - Capa de dominio
3. `src/main/java/com/mx/core/application/` - Casos de uso

### 🔐 Implementar seguridad
1. [docs/RBAC_DOCUMENTATION.md](../docs/RBAC_DOCUMENTATION.md) - Sistema RBAC
2. `src/main/java/com/mx/core/interfaces/security/` - Filtros JWT
3. [bruno/02 - Auth/](../bruno/02%20-%20Auth/) - Probar autenticación

### 📊 Monitorear la aplicación
1. [docs/OBSERVABILITY.md](../docs/OBSERVABILITY.md) - Métricas y logging
2. [docs/VALIDACION_LOGGING.md](../docs/VALIDACION_LOGGING.md) - Validación del logging
3. `src/main/resources/logback-spring.xml` - Configuración de logs

### 🧪 Ejecutar tests
1. [docs/TESTING.md](../docs/TESTING.md) - Guía de testing
2. `./gradlew test` - Ejecutar todos los tests
3. `build/reports/tests/test/index.html` - Ver reportes

### 🚀 Desplegar a producción
1. [docs/FINALIZACION_V1.0.0.md](../docs/FINALIZACION_V1.0.0.md) - Checklist pre-producción
2. [docs/CONFIGURATION.md](../docs/CONFIGURATION.md) - Variables de entorno
3. `./gradlew clean build` - Build de producción

---

## 🎨 Convenciones del Proyecto

### Nomenclatura de Paquetes
- `domain/` → Lógica de negocio pura (sin dependencias externas)
- `application/` → Casos de uso y servicios de aplicación
- `infrastructure/` → Implementaciones técnicas (BD, external services)
- `interfaces/` → API REST, controllers, DTOs

### Nomenclatura de Clases
- **Entidades de Dominio:** `User`, `Role`, `Permission` (sin sufijos)
- **Entidades JPA:** `UserEntity`, `RoleEntity` (sufijo Entity)
- **DTOs Request:** `CreateUserRequest`, `LoginRequest` (sufijo Request)
- **DTOs Response:** `UserResponse`, `LoginResponse` (sufijo Response)
- **Servicios:** `UserService`, `AuthService` (sufijo Service)
- **Repositorios:** `UserRepository` (sufijo Repository)
- **Mappers:** `UserPersistenceMapper`, `UserRestMapper` (sufijo Mapper)

### Flujo de Datos
```
HTTP Request
    ↓
Controller (interfaces/)
    ↓
DTO → Mapper → Domain Model
    ↓
Service (application/)
    ↓
Repository Port (application/port/out/)
    ↓
Repository Adapter (infrastructure/persistence/adapter/)
    ↓
JPA Repository
    ↓
Database
```

---

## 📚 Recursos Adicionales

- **Bruno:** https://www.usebruno.com/
- **Spring Boot:** https://spring.io/projects/spring-boot
- **Flyway:** https://flywaydb.org/
- **Jacoco:** https://www.jacoco.org/
- **Cucumber:** https://cucumber.io/

---

**Última actualización:** 13 de Febrero de 2026  
**Versión:** 1.0.0
