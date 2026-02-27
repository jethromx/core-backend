# 📚 Documentación Core Backend

Índice completo de la documentación del proyecto Core Backend API.

## 🚀 Inicio Rápido

- **[QUICKSTART.md](QUICKSTART.md)** - Guía de inicio rápido para ejecutar el proyecto
- **[README.md](../README.md)** - Información general del proyecto

## 📖 Documentación de APIs

### Autenticación y Usuarios
- **[USERS_CRUD_API.md](USERS_CRUD_API.md)** - API completa de gestión de usuarios
- **[SESSION_ENTERPRISE_STATUS.md](SESSION_ENTERPRISE_STATUS.md)** - Gestión de sesiones empresariales

### Control de Acceso
- **[RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md)** - Role-Based Access Control (RBAC)
- **[ROLE_CRUD_DOCUMENTATION.md](ROLE_CRUD_DOCUMENTATION.md)** - API de gestión de roles

### Auditoría
- **[AUDIT_DOCUMENTATION.md](AUDIT_DOCUMENTATION.md)** - Sistema de auditoría y logs

## 🏗️ Arquitectura y Configuración

- **[ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md)** - Revisión de arquitectura del sistema
- **[CONFIGURATION.md](CONFIGURATION.md)** - Guía de configuración del proyecto
- **[FLYWAY.md](FLYWAY.md)** - Migraciones de base de datos con Flyway

## 🚀 CI/CD y DevOps

- **[CI_CD_PIPELINE.md](CI_CD_PIPELINE.md)** - Pipeline completo de GitHub Actions
- **[DOCKER_SETUP_SUMMARY.md](DOCKER_SETUP_SUMMARY.md)** - Configuración de Docker
- **[DOCKER_CI_CD.md](DOCKER_CI_CD.md)** - Integración Docker con CI/CD

## 📊 Observabilidad y Testing

- **[OBSERVABILITY.md](OBSERVABILITY.md)** - Métricas, logging y monitoreo
- **[VALIDACION_LOGGING.md](VALIDACION_LOGGING.md)** - Validación del sistema de logging
- **[TESTING.md](TESTING.md)** - Guía de testing y cobertura

## 🎯 Release Notes

- **[FINALIZACION_V1.0.0.md](FINALIZACION_V1.0.0.md)** - Estado final de la versión 1.0.0
- **[MEJORAS_FINALES_V1.0.0.md](MEJORAS_FINALES_V1.0.0.md)** - Mejoras aplicadas para v1.0.0

## 🤝 Contribución

- **[CONTRIBUTING.md](CONTRIBUTING.md)** - Guía para contribuir al proyecto

---

## 📁 Estructura de la Documentación

```
docs/
├── README.md                           # Este archivo - índice de documentación
│
├── 🚀 Inicio Rápido
│   ├── QUICKSTART.md                   # Guía de inicio rápido
│   └── CONFIGURATION.md                # Configuración del proyecto
│
├── 📖 APIs
│   ├── USERS_CRUD_API.md              # API de usuarios
│   ├── ROLE_CRUD_DOCUMENTATION.md     # API de roles
│   ├── RBAC_DOCUMENTATION.md          # Sistema RBAC
│   ├── AUDIT_DOCUMENTATION.md         # API de auditoría
│   └── SESSION_ENTERPRISE_STATUS.md   # Gestión de sesiones
│
├── 🏗️ Arquitectura
│   ├── ARCHITECTURE_REVIEW.md         # Revisión de arquitectura
│   └── FLYWAY.md                      # Migraciones de BD
│
├── 📊 Observabilidad
│   ├── OBSERVABILITY.md               # Métricas y monitoreo
│   ├── VALIDACION_LOGGING.md          # Validación de logging
│   └── TESTING.md                     # Testing y cobertura
│
├── 🎯 Release Notes
│   ├── FINALIZACION_V1.0.0.md        # Release v1.0.0
│   └── MEJORAS_FINALES_V1.0.0.md     # Mejoras v1.0.0
│
└── 🤝 Contribución
    └── CONTRIBUTING.md                 # Guía de contribución
```

---

## 🔍 Búsqueda Rápida

### Por Funcionalidad

**Autenticación:**
- Login/Logout → [USERS_CRUD_API.md](USERS_CRUD_API.md#autenticación)
- JWT Tokens → [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md#jwt)
- Refresh Token → [SESSION_ENTERPRISE_STATUS.md](SESSION_ENTERPRISE_STATUS.md)

**Usuarios:**
- CRUD Usuarios → [USERS_CRUD_API.md](USERS_CRUD_API.md)
- Gestión de Roles → [ROLE_CRUD_DOCUMENTATION.md](ROLE_CRUD_DOCUMENTATION.md)
- Permisos → [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md)

**Seguridad:**
- RBAC → [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md)
- Auditoría → [AUDIT_DOCUMENTATION.md](AUDIT_DOCUMENTATION.md)
- Rate Limiting → [OBSERVABILITY.md](OBSERVABILITY.md#rate-limiting)

**Operaciones:**
- Health Checks → [OBSERVABILITY.md](OBSERVABILITY.md#health)
- Métricas → [OBSERVABILITY.md](OBSERVABILITY.md#metrics)
- Logging → [VALIDACION_LOGGING.md](VALIDACION_LOGGING.md)

### Por Rol

**Desarrolladores:**
1. [QUICKSTART.md](QUICKSTART.md) - Empezar a desarrollar
2. [ARCHITECTURE_REVIEW.md](ARCHITECTURE_REVIEW.md) - Entender la arquitectura
3. [TESTING.md](TESTING.md) - Ejecutar tests
4. [CONTRIBUTING.md](CONTRIBUTING.md) - Contribuir código

**DevOps:**
1. [CONFIGURATION.md](CONFIGURATION.md) - Configurar entornos
2. [FLYWAY.md](FLYWAY.md) - Gestionar migraciones
3. [OBSERVABILITY.md](OBSERVABILITY.md) - Monitorear aplicación
4. [FINALIZACION_V1.0.0.md](FINALIZACION_V1.0.0.md) - Deploy v1.0.0

**Product Owners:**
1. [USERS_CRUD_API.md](USERS_CRUD_API.md) - Capacidades de usuarios
2. [RBAC_DOCUMENTATION.md](RBAC_DOCUMENTATION.md) - Control de acceso
3. [AUDIT_DOCUMENTATION.md](AUDIT_DOCUMENTATION.md) - Auditoría y compliance

**QA:**
1. [TESTING.md](TESTING.md) - Estrategia de testing
2. [USERS_CRUD_API.md](USERS_CRUD_API.md) - Casos de prueba
3. [AUDIT_DOCUMENTATION.md](AUDIT_DOCUMENTATION.md) - Verificar auditoría

---

## 🧪 Cliente API - Bruno

Para probar el API directamente, consulta la colección de Bruno en:
- **[../bruno/](../bruno/)** - Colección completa de requests
- **[../bruno/README.md](../bruno/README.md)** - Guía de uso de Bruno

---

## 📝 Versionado de Documentación

Esta documentación corresponde a **Core Backend v1.0.0**.

Para versiones anteriores o futuras, consulta el historial de commits en Git.

---

## 🆘 Soporte

¿Necesitas ayuda?
1. Busca en la documentación usando el índice de arriba
2. Revisa los ejemplos en la colección de Bruno
3. Consulta el código fuente en `/src`
4. Abre un issue en el repositorio

---

**Última actualización:** 13 de Febrero de 2026  
**Versión:** 1.0.0
