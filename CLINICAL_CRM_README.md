# 🏥 Clinical CRM - Feature Branch

**Branch:** `feature/clinical-crm`  
**Base:** `v1.0.0`  
**Status:** 📋 Planning Complete - Ready for Development  
**Start Date:** 16 de febrero de 2026

---

## 🎯 Objetivo

Desarrollar un mini-CRM clínico sobre la base del Core Backend v1.0.0 para gestión de consultorios privados.

---

## 📚 Documentación

### Documentos de Planificación

1. **[CLINICAL_CRM_PLAN.md](docs/CLINICAL_CRM_PLAN.md)**
   - Visión completa del producto
   - MVP scope (6 sprints)
   - Roles y permisos
   - Modelo de datos
   - Matriz RBAC

2. **[CLINICAL_CRM_STRUCTURE.md](docs/CLINICAL_CRM_STRUCTURE.md)**
   - Arquitectura hexagonal adaptada
   - Estructura de carpetas
   - Migraciones de BD
   - Convenciones de nombres
   - Permisos SQL

3. **[CLINICAL_CRM_SPRINT1.md](docs/CLINICAL_CRM_SPRINT1.md)**
   - Tareas detalladas del Sprint 1
   - Estimaciones por tarea
   - Ejemplos de código
   - Criterios de aceptación
   - Checklist de completitud

---

## 🏗️ Roadmap MVP (12 semanas)

### ✅ Sprint 0: Planificación (Completado)
- Documentación completa
- Estructura definida
- Base v1.0.0 estable

### 🔄 Sprint 1: Gestión de Pacientes (Semana 1-2)
- Roles y permisos clínicos
- Domain model Patient
- CRUD completo con RBAC
- Tests (>75% cobertura)

### 📋 Sprint 2: Gestión de Citas (Semana 3-4)
- Domain model Appointment
- Validación de disponibilidad
- Calendario de citas
- Confirmación de asistencia

### 📝 Sprint 3: Servicios y Horarios (Semana 5-6)
- Catálogo de servicios
- Configuración de horarios
- Bloqueos de agenda
- Cálculo de disponibilidad

### 🩺 Sprint 4: Notas Clínicas (Semana 7-8)
- SessionNote con seguridad estricta
- Historial clínico
- Exportación a PDF
- RBAC ultra-restrictivo

### 💰 Sprint 5: Pagos (Semana 9-10)
- Registro de pagos
- Historial financiero
- Reportes básicos
- Estados de pago

### 🔔 Sprint 6: Recordatorios (Semana 11-12)
- Scheduler automático
- Integración con email
- Configuración del consultorio
- Polishing final

---

## 👥 Roles del Sistema

| Rol | Descripción | Permisos Clave |
|-----|-------------|----------------|
| **ADMIN** | Dueño del consultorio | Control total, reportes, configuración |
| **PROFESIONAL** | Médico/Psicólogo/etc | Sus pacientes, citas, notas, pagos |
| **ASISTENTE** | Recepcionista | Agenda, pagos, NO ve notas clínicas |

---

## 🗂️ Funcionalidades Core

### Gestión de Pacientes
- ✅ Registro con información completa
- ✅ Contacto de emergencia
- ✅ Asignación a profesional
- ✅ Búsqueda y filtrado
- ✅ Estados (activo/inactivo)

### Gestión de Citas
- ✅ Agendar con validación de horario
- ✅ Reprogramar/Cancelar
- ✅ Confirmar asistencia
- ✅ Estados (programada, completada, cancelada, inasistencia)
- ✅ Vista calendario

### Notas de Sesión
- ✅ Motivo de consulta
- ✅ Observaciones clínicas
- ✅ Diagnóstico
- ✅ Plan de tratamiento
- ✅ Solo visible para profesional y admin

### Pagos
- ✅ Registro por cita
- ✅ Métodos de pago
- ✅ Estados (pagado, pendiente, parcial)
- ✅ Reportes financieros
- ✅ Comprobantes

### Servicios
- ✅ Catálogo de servicios
- ✅ Duración y precio
- ✅ Profesionales que lo ofrecen

### Horarios
- ✅ Configuración semanal
- ✅ Bloqueos (vacaciones, etc.)
- ✅ Validación de disponibilidad

### Recordatorios
- ✅ 24h antes de la cita
- ✅ Email/SMS
- ✅ Configuración por consultorio

---

## 🛠️ Stack Tecnológico

**Base (v1.0.0):**
- Java 21 + Spring Boot 4.0.2
- PostgreSQL + Flyway
- JWT + RBAC + Rate Limiting
- Observabilidad (logs + metrics)
- i18n + Export + Email

**Adicional (CRM):**
- Spring Scheduler (recordatorios)
- Enhanced RBAC (permisos granulares)
- Validation por contexto

---

## 🚀 Cómo Empezar

### 1. Checkout de la rama
```bash
git checkout feature/clinical-crm
```

### 2. Leer documentación
```bash
# Orden recomendado:
1. docs/CLINICAL_CRM_PLAN.md          # Visión general
2. docs/CLINICAL_CRM_STRUCTURE.md    # Arquitectura
3. docs/CLINICAL_CRM_SPRINT1.md      # Empezar a codear
```

### 3. Iniciar Sprint 1
```bash
# Crear primera migración
touch src/main/resources/db/migration/V13__insert_clinical_roles.sql

# Crear estructura de paquetes
mkdir -p src/main/java/com/mx/core/domain/model/clinical
mkdir -p src/main/java/com/mx/core/domain/valueobject/clinical
# ... (ver STRUCTURE.md)
```

### 4. Ejecutar tests
```bash
./gradlew test
./gradlew jacocoTestReport
```

---

## 📊 Métricas de Éxito

### Técnicas
- ✅ Cobertura de tests > 70%
- ✅ API response time < 200ms (p95)
- ✅ 0 errores de seguridad RBAC
- ✅ Auditoría en operaciones sensibles

### Funcionales (MVP)
- ✅ 100+ pacientes registrados
- ✅ 500+ citas agendadas
- ✅ 300+ notas clínicas
- ✅ 400+ pagos registrados
- ✅ 200+ recordatorios enviados

---

## 🔐 Seguridad

### Consideraciones Críticas

**Notas Clínicas:**
- 🔒 Solo accesibles por el profesional que las creó y admins
- 🔒 Asistentes NO pueden ver notas
- 🔒 Auditoría de cada acceso
- 🔒 Encriptación en reposo (futuro)

**RBAC:**
- 🔒 Permisos granulares por recurso
- 🔒 Validación en servicio Y controller
- 🔒 Tests exhaustivos de permisos
- 🔒 Logs de acceso denegado

**Compliance:**
- 🔒 GDPR: derecho al olvido
- 🔒 Exportación de datos del paciente
- 🔒 Backup automático
- 🔒 Retención de datos configurable

---

## 📝 Convenciones

### Commits
```
feat(clinical): add Patient domain model
fix(clinical): correct RBAC validation in appointments
test(clinical): add integration tests for payments
docs(clinical): update API documentation
```

### Branches
```
feature/clinical-crm          # Main feature branch
feature/clinical-patients     # Sub-features if needed
feature/clinical-appointments
```

### Code Style
- Seguir convenciones del core
- JavaDoc en clases de dominio
- Tests para cada caso de uso
- DTOs separados por feature

---

## 🤝 Contribuir

1. **Leer documentación** completa del sprint actual
2. **Crear issue** para la tarea específica
3. **Implementar** siguiendo arquitectura hexagonal
4. **Tests** > 75% cobertura
5. **Code review** antes de merge
6. **Actualizar docs** si es necesario

---

## 📞 Soporte

**Documentación:** Ver carpeta `docs/CLINICAL_CRM_*.md`  
**Issues:** GitHub Issues con label `clinical-crm`  
**Base:** Core Backend v1.0.0 (ver main branch)

---

## ✅ Status Actual

```
📋 Planificación:    100% ✅
🏗️ Implementación:     0% ⏳
🧪 Testing:            0% ⏳
📚 Documentación:     30% ⏳
```

**Próximo paso:** Iniciar Sprint 1 - Gestión de Pacientes 🚀

---

**Branch creada el:** 16 de febrero de 2026  
**Última actualización:** 16 de febrero de 2026  
**Commits:** 1 (planning)  
**Ready for development:** ✅ YES
