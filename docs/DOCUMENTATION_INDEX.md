# 📚 Índice de Documentación - Core Backend v1.0.0

Guía completa de navegación de toda la documentación del proyecto.

---

## 🚀 Inicio Rápido

Si es tu primera vez con el proyecto, sigue este orden:

1. **[README.md](README.md)** - Visión general del proyecto
2. **[QUICKSTART.md](QUICKSTART.md)** - Guía de 5 minutos para correr el proyecto
3. **[ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md)** - Entender la arquitectura hexagonal

---

## 📖 Documentación Principal

### Documentación General

| Documento | Descripción | Audiencia |
|-----------|-------------|-----------|
| [README.md](README.md) | Documentación principal del proyecto | Todos |
| [CHANGELOG.md](CHANGELOG.md) | Historial de versiones y cambios | Todos |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Guía para contribuir al proyecto | Desarrolladores |
| [LICENSE](LICENSE) | Licencia MIT del proyecto | Legal |
| [VERSION_1.0.0_STABLE_RELEASE.md](VERSION_1.0.0_STABLE_RELEASE.md) | Release Review completo v1.0.0 | Tech Leads |

### Guías de Inicio

| Documento | Descripción | Tiempo |
|-----------|-------------|--------|
| [.env.example](.env.example) | Template de variables de entorno | 2 min |
| [QUICKSTART.md](QUICKSTART.md) | Inicio rápido con ejemplos prácticos | 5 min |
| [CONFIGURATION.md](CONFIGURATION.md) | Variables y configuración completa | 15 min |

### Arquitectura y Diseño

| Documento | Descripción | Nivel |
|-----------|-------------|-------|
| [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md) | Análisis completo de arquitectura hexagonal | Avanzado |

### Funcionalidades

| Documento | Descripción | Funcionalidad |
|-----------|-------------|---------------|
| [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md) | Control de acceso basado en roles | Seguridad |
| [ROLE_CRUD_DOCUMENTATION.md](ROLE_CRUD_DOCUMENTATION.md) | Gestión de roles y permisos | Seguridad |
| [USERS_CRUD_API.md](USERS_CRUD_API.md) | CRUD completo de usuarios con filtros | API REST |
| [SESSION_ENTERPRISE_STATUS.md](SESSION_ENTERPRISE_STATUS.md) | Gestión de sesiones enterprise | Seguridad |
| [AUDIT_DOCUMENTATION.md](AUDIT_DOCUMENTATION.md) | Sistema de auditoría y trazabilidad | Compliance |
| [OBSERVABILITY.md](OBSERVABILITY.md) | Logging, métricas y monitoreo | Observabilidad |
| [FLYWAY.md](FLYWAY.md) | Migraciones de BD + Troubleshooting | Base de Datos |
| [CI_CD_PIPELINE.md](CI_CD_PIPELINE.md) | **Pipeline CI/CD completo con GitHub Actions** | **DevOps** |
| [CI_CD_QUICKSTART.md](CI_CD_QUICKSTART.md) | **Guía rápida de uso del pipeline (5 min)** | **DevOps** |
| [DOCKER_CI_CD.md](DOCKER_CI_CD.md) | Docker y CI/CD con GitHub Actions | DevOps |

### Testing y Calidad

| Documento | Descripción | Cobertura |
|-----------|-------------|-----------|
| [TESTING.md](TESTING.md) | Guía completa de testing + Configuración de BD | ~56% |

---

## 🎯 Guías por Rol

### Para Nuevos Desarrolladores

**Orden recomendado:**

1. [README.md](README.md) - Visión general
2. [QUICKSTART.md](QUICKSTART.md) - Correr el proyecto
3. [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md) - Entender la arquitectura
4. [CONTRIBUTING.md](CONTRIBUTING.md) - Cómo contribuir
5. Código fuente con JavaDoc

**Tiempo estimado:** 2-3 horas

### Para Arquitectos/Tech Leads

**Documentos clave:**

- [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md) - Decisiones arquitecturales
- [CHANGELOG.md](CHANGELOG.md) - Decisiones de diseño
- [TESTING.md](TESTING.md) - Estrategia de testing

**Tiempo estimado:** 1-2 horas

### Para DevOps/SRE

**Documentos clave:**

- [CI_CD_QUICKSTART.md](CI_CD_QUICKSTART.md) - Guía rápida del pipeline (5 min)
- [CI_CD_PIPELINE.md](CI_CD_PIPELINE.md) - Pipeline completo de GitHub Actions
- [DOCKER_CI_CD.md](DOCKER_CI_CD.md) - Docker y pipelines de CI/CD
- [CONFIGURATION.md](CONFIGURATION.md) - Variables de entorno
- [OBSERVABILITY.md](OBSERVABILITY.md) - Logs y métricas
- [QUICKSTART.md](QUICKSTART.md) - Deploy rápido

**Tiempo estimado:** 1-2 horas

### Para QA/Testers

**Documentos clave:**

- [TESTING.md](TESTING.md) - Estrategia y ejecución de tests
- [QUICKSTART.md](QUICKSTART.md) - Ejemplos de API
- [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md) - Casos de prueba de seguridad

**Tiempo estimado:** 1 hora

---

## 📋 Checklist de Onboarding

### Día 1 - Setup y Entendimiento

- [ ] Leer [README.md](README.md)
- [ ] Seguir [QUICKSTART.md](QUICKSTART.md)
- [ ] Correr la aplicación localmente
- [ ] Explorar Swagger UI
- [ ] Hacer login con usuario de prueba
- [ ] Ejecutar `./gradlew test`

### Día 2 - Arquitectura

- [ ] Leer [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md)
- [ ] Explorar estructura de packages
- [ ] Leer JavaDoc de clases principales:
  - `AuthService`
  - `JwtTokenProvider`
  - `JwtAuthenticationFilter`
  - `CorrelationIdFilter`
  - `RequestLoggingFilter`
- [ ] Entender flujo de request completo

### Día 3 - Testing y Contribución

- [ ] Leer [TESTING.md](TESTING.md)
- [ ] Ejecutar tests y ver reportes
- [ ] Leer [CONTRIBUTING.md](CONTRIBUTING.md)
- [ ] Crear un branch de prueba
- [ ] Hacer un pequeño cambio
- [ ] Escribir test para el cambio
- [ ] Hacer commit siguiendo convenciones

### Día 4 - Funcionalidades

- [ ] Leer [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md)
- [ ] Probar endpoints con diferentes roles
- [ ] Leer [OBSERVABILITY.md](OBSERVABILITY.md)
- [ ] Ver logs en consola y archivo

### Día 5 - Práctica

- [ ] Implementar una feature pequeña siguiendo [CONTRIBUTING.md](CONTRIBUTING.md)
- [ ] Escribir tests
- [ ] Documentar con JavaDoc
- [ ] Code review con el equipo

---

## 🔍 Búsqueda Rápida

### ¿Cómo hago X?

| Pregunta | Documento | Sección |
|----------|-----------|---------|
| ¿Cómo inicio el proyecto? | [QUICKSTART.md](QUICKSTART.md) | Inicio Rápido |
| ¿Cómo configuro variables? | [CONFIGURATION.md](CONFIGURATION.md) | Variables de Entorno |
| ¿Cómo agrego una funcionalidad? | [CONTRIBUTING.md](CONTRIBUTING.md) | Agregar Funcionalidades |
| ¿Cómo escribo tests? | [TESTING.md](TESTING.md) | Escribir Nuevos Tests |
| ¿Cómo funcionan los roles? | [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md) | Sistema RBAC |
| ¿Dónde van los logs? | [OBSERVABILITY.md](OBSERVABILITY.md) | Logging |
| ¿Por qué esta arquitectura? | [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md) | Decisiones |

### ¿Dónde está X?

| Busco | Ubicación | Archivo |
|-------|-----------|---------|
| **Modelos de dominio** | `domain/model/` | `User.java`, `Role.java` |
| **Casos de uso** | `application/service/` | `*Service.java` |
| **Controllers** | `interfaces/rest/controller/` | `*Controller.java` |
| **Configuración** | `infrastructure/config/` | `*Config.java` |
| **Tests** | `src/test/java/` | `*Test.java` |
| **Migraciones BD** | `src/main/resources/db/migration/` | `V*.sql` |
| **Configuración app** | `src/main/resources/` | `application*.yml` |

---

## 📊 Diagramas y Visuales

### Arquitectura

```
┌──────────────────────────────────────┐
│         INTERFACES                   │  ← REST, Filters, Handlers
│    (Adaptadores Entrada)             │
└───────────────┬──────────────────────┘
                │
                ▼
┌──────────────────────────────────────┐
│        APPLICATION                   │  ← Use Cases, Ports
│      (Lógica Aplicación)             │
└───────────────┬──────────────────────┘
                │
                ▼
┌──────────────────────────────────────┐
│          DOMAIN                      │  ← Entities, Value Objects
│      (Lógica Negocio)                │
└──────────────────────────────────────┘
                ▲
                │
┌───────────────┴──────────────────────┐
│      INFRASTRUCTURE                  │  ← JPA, Security, Config
│    (Adaptadores Salida)              │
└──────────────────────────────────────┘
```

### Flujo de Autenticación

```
1. Login (POST /api/v1/auth/login)
   ↓
2. Obtener access + refresh tokens
   ↓
3. Usar access token en requests
   Header: Authorization: Bearer <access-token>
   ↓
4. Cuando expira (15 min)
   ↓
5. Refresh (POST /api/v1/auth/refresh)
   Enviar: { "refreshToken": "<refresh-token>" }
   ↓
6. Obtener nuevos tokens
   ↓
7. Logout (POST /api/v1/auth/logout)
   Revocar refresh token
```

### Flujo de Request

```
HTTP Request
  → CorrelationIdFilter (genera correlationId)
    → RequestLoggingFilter (loguea + genera requestId)
      → RateLimitFilter (verifica límites)
        → JwtAuthenticationFilter (valida JWT)
          → Spring Security (verifica roles)
            → Controller
              → Use Case
                → Domain Logic
                  → Repository Port
                    → Repository Adapter
                      → JPA
                        → PostgreSQL
```

---

## 🔗 Enlaces Externos

### Documentación de Tecnologías

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Flyway Documentation](https://flywaydb.org/documentation/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)

### Arquitectura y Patrones

- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
- [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Domain-Driven Design](https://martinfowler.com/bliki/DomainDrivenDesign.html)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)

---

## 📝 Notas de Documentación

### Última Actualización

- **Fecha:** 13 de Febrero de 2026
- **Versión:** 1.0.0
- **Autor:** Core Team

### Estado de la Documentación

| Documento | Estado | Cobertura |
|-----------|--------|-----------|
| README.md | ✅ Completo | 100% |
| QUICKSTART.md | ✅ Completo | 100% |
| CONFIGURATION.md | ✅ Completo | 100% |
| TESTING.md | ✅ Completo | 100% |
| ARCHITECTURE_REVIEW.md | ✅ Completo | 100% |
| RBAC_DOCUMENTATION.md | ✅ Completo | 100% |
| ROLE_CRUD_DOCUMENTATION.md | ✅ Completo | 100% |
| OBSERVABILITY.md | ✅ Completo | 100% |
| CHANGELOG.md | ✅ Completo | 100% |
| CONTRIBUTING.md | ✅ Completo | 100% |
| JavaDoc | ✅ Completo | Componentes clave |

### Comentarios sobre JavaDoc

Los siguientes componentes tienen JavaDoc completo:

- ✅ `AuthService` - Servicio de autenticación
- ✅ `JwtTokenProvider` - Generación de tokens
- ✅ `JwtAuthenticationFilter` - Filtro JWT
- ✅ `CorrelationIdFilter` - Filtro de correlación
- ✅ `RequestLoggingFilter` - Filtro de logging
- ✅ `DevSeedRunner` - Seeds de desarrollo

---

## ✅ Verificación de Documentación

Usa este checklist para verificar que la documentación está completa:

- [x] README con overview completo
- [x] QUICKSTART con pasos probados
- [x] CONFIGURATION con todas las variables
- [x] TESTING con ejemplos de cada tipo
- [x] ARCHITECTURE_REVIEW con análisis detallado
- [x] RBAC_DOCUMENTATION con flujos de seguridad
- [x] OBSERVABILITY con ejemplos de logs
- [x] CHANGELOG con historial de versión
- [x] CONTRIBUTING con guías para desarrolladores
- [x] JavaDoc en componentes principales
- [x] Diagramas de arquitectura
- [x] Ejemplos de código
- [x] Scripts de inicio (docker-compose, gradlew)

---

## 🎓 Recursos de Aprendizaje

### Videos Recomendados (externos)

- [Hexagonal Architecture Explained](https://www.youtube.com/results?search_query=hexagonal+architecture)
- [Spring Security JWT Tutorial](https://www.youtube.com/results?search_query=spring+security+jwt)
- [Clean Code Principles](https://www.youtube.com/results?search_query=clean+code)

### Artículos Recomendados

- [Martin Fowler - CQRS](https://martinfowler.com/bliki/CQRS.html)
- [Baeldung - Spring Security](https://www.baeldung.com/security-spring)
- [DZone - Hexagonal Architecture](https://dzone.com/articles/hexagonal-architecture)

---

## 📞 Soporte y Contacto

### ¿Dudas sobre la Documentación?

1. Revisa el documento correspondiente
2. Busca en el índice de este archivo
3. Consulta el FAQ en [CONTRIBUTING.md](CONTRIBUTING.md)
4. Crea un issue si algo no está claro

### Reportar Errores en Documentación

Si encuentras errores o información faltante:

1. Crea un issue con label `documentation`
2. Incluye:
   - Documento afectado
   - Sección específica
   - Error o mejora sugerida

---

## 🚀 ¡Comienza Ahora!

**Primer paso:** Lee el [README.md](README.md)  
**Segundo paso:** Sigue el [QUICKSTART.md](QUICKSTART.md)  
**Tercer paso:** ¡Empieza a desarrollar! 🎉

---

**Core Backend v1.0.0** - Documentación Completa  
*Última actualización: 13 de Febrero de 2026*
