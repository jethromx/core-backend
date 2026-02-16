# 🏥 Clinical CRM - Plan de Implementación

**Proyecto:** Mini-CRM Clínico  
**Base:** Core Backend v1.0.0  
**Rama:** `feature/clinical-crm`  
**Fecha inicio:** 16 de febrero de 2026  
**Estado:** 📋 Planificación

---

## 🎯 Visión del Producto

Sistema de gestión clínica (CRM) para consultorios privados que permite gestionar pacientes, agendar citas, llevar historiales clínicos y controlar pagos de forma simple y eficiente.

### Usuarios Objetivo

- **Consultorios privados pequeños/medianos** (1-10 profesionales)
- **Psicólogos, Nutriólogos, Fisioterapeutas, etc.**
- **Asistentes/Recepcionistas**

### Propuesta de Valor

✅ **Simplicidad** - Interfaz intuitiva sin curva de aprendizaje  
✅ **Seguridad** - Datos sensibles protegidos con RBAC  
✅ **Flexibilidad** - Adaptable a diferentes tipos de consultorios  
✅ **Eficiencia** - Automatización de recordatorios y seguimiento  

---

## 👥 Roles y Permisos

### 🔴 ADMIN (Dueño del Consultorio)

**Responsabilidades:**
- Configurar consultorio y servicios
- Gestionar usuarios del sistema (crear profesionales/asistentes)
- Ver reportes financieros y estadísticas
- Configurar horarios y disponibilidad
- Control total del sistema

**Permisos:**
```
ADMIN_VIEW_ALL_DATA
ADMIN_MANAGE_USERS
ADMIN_MANAGE_SERVICES
ADMIN_VIEW_FINANCIAL_REPORTS
ADMIN_MANAGE_SETTINGS
ADMIN_VIEW_ALL_APPOINTMENTS
ADMIN_VIEW_ALL_PATIENTS
ADMIN_VIEW_ALL_PAYMENTS
```

### 🔵 PROFESIONAL (Psicólogo/Nutriólogo/Fisioterapeuta)

**Responsabilidades:**
- Gestionar sus propios pacientes
- Agendar y gestionar sus citas
- Crear y ver notas de sesión/historial clínico
- Ver pagos relacionados a sus servicios
- Configurar su disponibilidad

**Permisos:**
```
PROFESSIONAL_MANAGE_OWN_PATIENTS
PROFESSIONAL_MANAGE_OWN_APPOINTMENTS
PROFESSIONAL_VIEW_OWN_APPOINTMENTS
PROFESSIONAL_CREATE_SESSION_NOTES
PROFESSIONAL_VIEW_MEDICAL_HISTORY
PROFESSIONAL_VIEW_OWN_PAYMENTS
PROFESSIONAL_MANAGE_OWN_SCHEDULE
```

### 🟢 ASISTENTE (Recepción)

**Responsabilidades:**
- Agendar citas para profesionales
- Confirmar asistencia de pacientes
- Registrar pagos
- Ver información básica de pacientes (NO notas clínicas)
- Enviar recordatorios

**Permisos:**
```
ASSISTANT_MANAGE_APPOINTMENTS
ASSISTANT_VIEW_APPOINTMENTS
ASSISTANT_REGISTER_PAYMENTS
ASSISTANT_VIEW_PATIENT_BASIC_INFO
ASSISTANT_SEND_REMINDERS
ASSISTANT_CONFIRM_ATTENDANCE
```

**Restricciones:**
- ❌ NO puede ver notas de sesión
- ❌ NO puede ver diagnósticos
- ❌ NO puede ver historial clínico sensible
- ✅ Solo información de contacto y citas

---

## 🏗️ Arquitectura del Dominio

### Agregados Principales

```
ClinicalCRM/
├── Patient (Paciente)
│   ├── PersonalInfo
│   ├── ContactInfo
│   ├── MedicalHistory
│   └── EmergencyContact
│
├── Appointment (Cita)
│   ├── AppointmentInfo
│   ├── AttendanceStatus
│   └── AppointmentNotes
│
├── SessionNote (Nota de Sesión)
│   ├── SessionInfo
│   ├── ClinicalNotes
│   ├── Diagnosis
│   └── TreatmentPlan
│
├── Payment (Pago)
│   ├── PaymentInfo
│   ├── PaymentMethod
│   └── Invoice
│
├── Service (Servicio)
│   ├── ServiceInfo
│   ├── Pricing
│   └── Duration
│
├── Professional (Profesional)
│   ├── Specialization
│   ├── Schedule
│   └── ServiceOffered
│
└── Clinic (Consultorio)
    ├── ClinicInfo
    ├── Settings
    └── BusinessHours
```

---

## 📋 MVP - Funcionalidades Core

### Fase 1: Gestión de Pacientes (Semana 1-2)

**User Stories:**

**US-1.1: Registrar Paciente**
```
Como PROFESIONAL o ASISTENTE
Quiero registrar un nuevo paciente con información básica
Para tener sus datos en el sistema
```
**Criterios:**
- Nombre completo, fecha de nacimiento, sexo
- Teléfono, email, dirección
- Contacto de emergencia
- Notas generales (no clínicas)

**US-1.2: Ver Lista de Pacientes**
```
Como PROFESIONAL
Quiero ver la lista de mis pacientes
Para acceder rápidamente a su información
```
**Criterios:**
- Paginación y búsqueda
- Filtros: activo/inactivo, profesional asignado
- Ordenamiento por nombre, fecha registro

**US-1.3: Editar Paciente**
```
Como PROFESIONAL
Quiero editar la información de un paciente
Para mantener sus datos actualizados
```

**US-1.4: Ver Detalle de Paciente**
```
Como PROFESIONAL
Quiero ver el detalle completo de un paciente
Para revisar su historial
```
**Criterios:**
- Info personal y contacto
- Historial de citas
- Notas de sesiones
- Pagos realizados

---

### Fase 2: Gestión de Citas (Semana 3-4)

**US-2.1: Agendar Cita**
```
Como PROFESIONAL o ASISTENTE
Quiero agendar una cita para un paciente
Para organizar la agenda del consultorio
```
**Criterios:**
- Seleccionar paciente, profesional, servicio
- Fecha y hora
- Duración automática según servicio
- Validar disponibilidad del profesional
- Enviar confirmación

**US-2.2: Ver Agenda/Calendario**
```
Como PROFESIONAL
Quiero ver mi agenda del día/semana/mes
Para conocer mis citas programadas
```
**Criterios:**
- Vista día, semana, mes
- Filtros por profesional, estado
- Código de colores por estado

**US-2.3: Modificar Cita**
```
Como PROFESIONAL o ASISTENTE
Quiero reprogramar una cita
Para ajustar cambios de horario
```
**Criterios:**
- Cambiar fecha/hora
- Notificar al paciente
- Validar disponibilidad

**US-2.4: Cancelar Cita**
```
Como PROFESIONAL o ASISTENTE
Quiero cancelar una cita
Para gestionar ausencias
```
**Criterios:**
- Motivo de cancelación
- Notificar al paciente
- Registrar en auditoría

**US-2.5: Confirmar Asistencia**
```
Como ASISTENTE
Quiero confirmar que un paciente llegó a su cita
Para llevar control de asistencia
```
**Criterios:**
- Marcar como: Asistió, No asistió, Cancelado
- Timestamp de confirmación

---

### Fase 3: Notas de Sesión (Semana 5-6)

**US-3.1: Crear Nota de Sesión**
```
Como PROFESIONAL
Quiero crear una nota de sesión después de cada cita
Para documentar el progreso del paciente
```
**Criterios:**
- Asociada a cita específica
- Motivo de consulta
- Observaciones clínicas
- Diagnóstico (opcional)
- Plan de tratamiento
- Próximos pasos
- SOLO visible para el profesional y admins

**US-3.2: Ver Historial de Notas**
```
Como PROFESIONAL
Quiero ver el historial de notas de un paciente
Para revisar su evolución
```
**Criterios:**
- Cronológico (más reciente primero)
- Búsqueda por fecha
- Exportar a PDF

**US-3.3: Editar Nota de Sesión**
```
Como PROFESIONAL
Quiero editar una nota que creé
Para corregir o ampliar información
```
**Criterios:**
- Solo el profesional que la creó puede editarla
- Registrar modificaciones en auditoría

---

### Fase 4: Gestión de Pagos (Semana 7-8)

**US-4.1: Registrar Pago**
```
Como PROFESIONAL o ASISTENTE
Quiero registrar el pago de una consulta
Para llevar control financiero
```
**Criterios:**
- Monto, método de pago (efectivo, tarjeta, transferencia)
- Asociado a cita específica
- Generar recibo/comprobante
- Estado: pagado, pendiente, parcial

**US-4.2: Ver Historial de Pagos**
```
Como PROFESIONAL
Quiero ver los pagos de mis pacientes
Para hacer seguimiento financiero
```
**Criterios:**
- Filtros por fecha, paciente, estado
- Total cobrado en periodo
- Pendientes de pago

**US-4.3: Reportes Financieros**
```
Como ADMIN
Quiero ver reportes de ingresos del consultorio
Para analizar el desempeño financiero
```
**Criterios:**
- Ingresos por periodo
- Ingresos por profesional
- Ingresos por servicio
- Estadísticas (promedio, total, tendencias)

---

### Fase 5: Servicios y Configuración (Semana 9)

**US-5.1: Crear Servicio**
```
Como ADMIN
Quiero crear servicios que se ofrecen en el consultorio
Para tener catálogo de servicios
```
**Criterios:**
- Nombre del servicio
- Descripción
- Duración (minutos)
- Precio
- Profesionales que lo ofrecen

**US-5.2: Gestionar Disponibilidad**
```
Como PROFESIONAL
Quiero configurar mi disponibilidad semanal
Para que solo se agenden citas en mis horarios
```
**Criterios:**
- Horarios por día de semana
- Bloqueos específicos (vacaciones, días libres)
- Duración de slots

**US-5.3: Configurar Consultorio**
```
Como ADMIN
Quiero configurar información del consultorio
Para personalizar el sistema
```
**Criterios:**
- Nombre, dirección, teléfono
- Logo
- Horarios de operación
- Recordatorios automáticos (activar/desactivar)

---

### Fase 6: Recordatorios (Semana 10)

**US-6.1: Recordatorios Automáticos**
```
Como SISTEMA
Quiero enviar recordatorios automáticos a pacientes
Para reducir inasistencias
```
**Criterios:**
- 24 horas antes de la cita
- Por email o SMS
- Incluir: fecha, hora, profesional, dirección

**US-6.2: Historial de Notificaciones**
```
Como ADMIN o PROFESIONAL
Quiero ver qué notificaciones se han enviado
Para verificar comunicación
```

---

## 🗂️ Modelo de Datos

### Patient (Paciente)

```java
Patient {
    UUID id
    String firstName
    String lastName
    LocalDate dateOfBirth
    Gender gender
    String phone
    String email
    Address address
    EmergencyContact emergencyContact
    UUID assignedProfessionalId
    PatientStatus status // ACTIVE, INACTIVE
    String generalNotes // Notas NO clínicas
    LocalDateTime createdAt
    LocalDateTime updatedAt
    UUID createdBy
}
```

### Appointment (Cita)

```java
Appointment {
    UUID id
    UUID patientId
    UUID professionalId
    UUID serviceId
    LocalDateTime scheduledAt
    int durationMinutes
    AppointmentStatus status // SCHEDULED, CONFIRMED, COMPLETED, CANCELLED, NO_SHOW
    String cancellationReason
    UUID confirmedBy
    LocalDateTime confirmedAt
    LocalDateTime createdAt
    UUID createdBy
}
```

### SessionNote (Nota de Sesión)

```java
SessionNote {
    UUID id
    UUID appointmentId
    UUID patientId
    UUID professionalId
    String chiefComplaint // Motivo de consulta
    String clinicalObservations
    String diagnosis
    String treatmentPlan
    String nextSteps
    LocalDateTime sessionDate
    LocalDateTime createdAt
    LocalDateTime updatedAt
}
```

### Payment (Pago)

```java
Payment {
    UUID id
    UUID appointmentId
    UUID patientId
    UUID professionalId
    BigDecimal amount
    PaymentMethod method // CASH, CARD, TRANSFER, OTHER
    PaymentStatus status // PAID, PENDING, PARTIAL, REFUNDED
    String receiptNumber
    String notes
    LocalDateTime paymentDate
    UUID registeredBy
    LocalDateTime createdAt
}
```

### Service (Servicio)

```java
Service {
    UUID id
    String name
    String description
    int durationMinutes
    BigDecimal price
    boolean active
    LocalDateTime createdAt
    LocalDateTime updatedAt
}
```

### ProfessionalSchedule (Horario)

```java
ProfessionalSchedule {
    UUID id
    UUID professionalId
    DayOfWeek dayOfWeek
    LocalTime startTime
    LocalTime endTime
    boolean active
}

ScheduleBlock {
    UUID id
    UUID professionalId
    LocalDate date
    LocalTime startTime
    LocalTime endTime
    BlockReason reason // VACATION, PERSONAL, MEETING, OTHER
    String notes
}
```

### Clinic (Consultorio)

```java
Clinic {
    UUID id
    String name
    String address
    String phone
    String email
    String logo // URL o base64
    String businessHours
    boolean reminderEnabled
    int reminderHoursBefore
    LocalDateTime createdAt
    LocalDateTime updatedAt
}
```

---

## 🔐 Matriz de Permisos por Recurso

| Recurso | ADMIN | PROFESIONAL | ASISTENTE |
|---------|-------|-------------|-----------|
| **Patients** |
| - Create | ✅ | ✅ | ✅ |
| - Read All | ✅ | ❌ (solo suyos) | ✅ (info básica) |
| - Update | ✅ | ✅ (solo suyos) | ✅ |
| - Delete | ✅ | ❌ | ❌ |
| **Appointments** |
| - Create | ✅ | ✅ | ✅ |
| - Read All | ✅ | ❌ (solo suyas) | ✅ |
| - Update | ✅ | ✅ (solo suyas) | ✅ |
| - Cancel | ✅ | ✅ (solo suyas) | ✅ |
| - Confirm Attendance | ✅ | ✅ | ✅ |
| **Session Notes** |
| - Create | ✅ | ✅ | ❌ |
| - Read | ✅ | ✅ (solo suyas) | ❌ |
| - Update | ✅ | ✅ (solo suyas) | ❌ |
| - Delete | ✅ | ❌ | ❌ |
| **Payments** |
| - Create | ✅ | ✅ | ✅ |
| - Read All | ✅ | ❌ (solo suyos) | ✅ |
| - Update | ✅ | ✅ (solo suyos) | ✅ |
| - Delete | ✅ | ❌ | ❌ |
| **Services** |
| - Create | ✅ | ❌ | ❌ |
| - Read | ✅ | ✅ | ✅ |
| - Update | ✅ | ❌ | ❌ |
| - Delete | ✅ | ❌ | ❌ |
| **Schedules** |
| - Manage Own | ✅ | ✅ | ❌ |
| - View All | ✅ | ❌ | ✅ |
| **Reports** |
| - Financial | ✅ | ❌ | ❌ |
| - Statistics | ✅ | ✅ (solo suyos) | ❌ |
| **Clinic Settings** |
| - Configure | ✅ | ❌ | ❌ |
| - View | ✅ | ✅ | ✅ |

---

## 🛣️ Plan de Implementación

### Sprint 1: Fundamentos (Semana 1-2)
- [ ] Definir nuevos roles en BD (ADMIN, PROFESIONAL, ASISTENTE)
- [ ] Crear permisos específicos de CRM
- [ ] Migración Flyway para modelo Patient
- [ ] Domain: Agregado Patient
- [ ] Application: PatientService
- [ ] Infrastructure: PatientRepository
- [ ] Interfaces: PatientController (CRUD)
- [ ] Tests unitarios + integración

### Sprint 2: Citas (Semana 3-4)
- [ ] Migración Flyway para Appointment
- [ ] Domain: Agregado Appointment
- [ ] Application: AppointmentService con validación de disponibilidad
- [ ] Infrastructure: AppointmentRepository
- [ ] Interfaces: AppointmentController
- [ ] Lógica de conflicto de horarios
- [ ] Tests

### Sprint 3: Servicios y Horarios (Semana 5-6)
- [ ] Migración Flyway para Service y Schedule
- [ ] Domain: Service, ProfessionalSchedule
- [ ] Application: ServiceService, ScheduleService
- [ ] Infrastructure: Repositories
- [ ] Interfaces: Controllers
- [ ] Tests

### Sprint 4: Notas Clínicas (Semana 7-8)
- [ ] Migración Flyway para SessionNote
- [ ] Domain: Agregado SessionNote
- [ ] Application: SessionNoteService con RBAC estricto
- [ ] Infrastructure: SessionNoteRepository
- [ ] Interfaces: SessionNoteController (solo PROFESIONAL y ADMIN)
- [ ] Tests de seguridad

### Sprint 5: Pagos (Semana 9-10)
- [ ] Migración Flyway para Payment
- [ ] Domain: Agregado Payment
- [ ] Application: PaymentService
- [ ] Infrastructure: PaymentRepository
- [ ] Interfaces: PaymentController
- [ ] Reportes básicos
- [ ] Tests

### Sprint 6: Recordatorios y Configuración (Semana 11-12)
- [ ] Migración para Clinic
- [ ] Scheduler para recordatorios
- [ ] Integración con servicio de email existente
- [ ] Panel de configuración
- [ ] Tests end-to-end

---

## 📊 Métricas de Éxito

### Técnicas
- ✅ Cobertura de tests > 70%
- ✅ 0 errores de compilación
- ✅ API response time < 200ms (p95)
- ✅ RBAC funcionando correctamente
- ✅ Auditoría en todas las operaciones sensibles

### Funcionales
- ✅ Registrar 100 pacientes
- ✅ Agendar 500 citas
- ✅ Crear 300 notas de sesión
- ✅ Registrar 400 pagos
- ✅ Enviar 200 recordatorios

---

## 🔍 Casos de Uso de Prueba RBAC

### Test Case 1: Asistente NO puede ver notas clínicas
```
GIVEN: Asistente autenticado
WHEN: GET /api/v1/session-notes/{id}
THEN: HTTP 403 Forbidden
```

### Test Case 2: Profesional solo ve sus pacientes
```
GIVEN: Profesional B autenticado
WHEN: GET /api/v1/patients
THEN: Lista solo pacientes asignados a Profesional B
```

### Test Case 3: Profesional no puede editar paciente de otro
```
GIVEN: Profesional B autenticado
WHEN: PUT /api/v1/patients/{idPacienteDelProfesionalA}
THEN: HTTP 403 Forbidden
```

### Test Case 4: Admin ve todo
```
GIVEN: Admin autenticado
WHEN: GET /api/v1/patients
THEN: Lista TODOS los pacientes del consultorio
```

### Test Case 5: Asistente puede agendar para cualquier profesional
```
GIVEN: Asistente autenticado
WHEN: POST /api/v1/appointments
THEN: HTTP 201 Created (para cualquier profesional)
```

---

## 📚 Documentación a Crear

- [ ] `CLINICAL_CRM_API.md` - Documentación de endpoints
- [ ] `CLINICAL_CRM_RBAC.md` - Matriz detallada de permisos
- [ ] `CLINICAL_CRM_WORKFLOWS.md` - Flujos de trabajo típicos
- [ ] `CLINICAL_CRM_DATABASE.md` - Modelo de datos detallado
- [ ] Actualizar Swagger con nuevos endpoints

---

## 🚀 Siguientes Pasos

1. **Revisar y aprobar este plan**
2. **Crear issues en GitHub** para cada Sprint
3. **Configurar milestones** (1 por sprint)
4. **Iniciar Sprint 1:** Fundamentos + Gestión de Pacientes
5. **Daily standups** para seguimiento

---

## 📝 Notas Adicionales

### Ventajas de usar Core Backend v1.0.0

✅ **Auth JWT + RBAC ya implementado** - Solo agregar roles/permisos específicos  
✅ **Auditoría lista** - Todas las operaciones quedan registradas  
✅ **Paginación y filtrado** - Reutilizar DTOs existentes  
✅ **Testing robusto** - Estructura de tests ya establecida  
✅ **Observabilidad** - Logs y métricas desde día 1  
✅ **i18n** - Mensajes en español/inglés  
✅ **Export** - Exportar reportes a PDF/Excel  
✅ **Email** - Envío de recordatorios ya funcional  

### Consideraciones de Seguridad

🔒 **Notas clínicas** - Encriptación en reposo (futuro)  
🔒 **GDPR/Compliance** - Derecho al olvido, exportación de datos  
🔒 **Backup automático** - Datos sensibles, estrategia de respaldo  
🔒 **Logs de acceso** - Quién vio qué nota y cuándo  

---

**Próximo paso:** Iniciar Sprint 1 🚀
