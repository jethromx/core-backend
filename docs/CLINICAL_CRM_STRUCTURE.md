# 🏥 Clinical CRM - Estructura de Dominio

**Proyecto:** Mini-CRM Clínico  
**Versión:** 1.0.0-MVP  
**Fecha:** 16 de febrero de 2026

---

## 📐 Arquitectura Hexagonal - Estructura de Carpetas

```
src/main/java/com/mx/core/
│
├── domain/
│   ├── model/
│   │   └── clinical/
│   │       ├── Patient.java
│   │       ├── Appointment.java
│   │       ├── SessionNote.java
│   │       ├── Payment.java
│   │       ├── Service.java
│   │       ├── ProfessionalSchedule.java
│   │       ├── ScheduleBlock.java
│   │       └── Clinic.java
│   │
│   ├── valueobject/
│   │   └── clinical/
│   │       ├── Address.java
│   │       ├── EmergencyContact.java
│   │       ├── AppointmentStatus.java
│   │       ├── PatientStatus.java
│   │       ├── PaymentMethod.java
│   │       ├── PaymentStatus.java
│   │       ├── Gender.java
│   │       └── BlockReason.java
│   │
│   └── exception/
│       └── clinical/
│           ├── PatientNotFoundException.java
│           ├── AppointmentConflictException.java
│           ├── InvalidScheduleException.java
│           └── UnauthorizedAccessException.java
│
├── application/
│   ├── port/
│   │   ├── in/
│   │   │   └── clinical/
│   │   │       ├── patient/
│   │   │       │   ├── CreatePatientUseCase.java
│   │   │       │   ├── UpdatePatientUseCase.java
│   │   │       │   ├── GetPatientUseCase.java
│   │   │       │   ├── ListPatientsUseCase.java
│   │   │       │   └── DeletePatientUseCase.java
│   │   │       │
│   │   │       ├── appointment/
│   │   │       │   ├── ScheduleAppointmentUseCase.java
│   │   │       │   ├── RescheduleAppointmentUseCase.java
│   │   │       │   ├── CancelAppointmentUseCase.java
│   │   │       │   ├── ConfirmAttendanceUseCase.java
│   │   │       │   └── ListAppointmentsUseCase.java
│   │   │       │
│   │   │       ├── sessionnote/
│   │   │       │   ├── CreateSessionNoteUseCase.java
│   │   │       │   ├── UpdateSessionNoteUseCase.java
│   │   │       │   ├── GetSessionNoteUseCase.java
│   │   │       │   └── ListSessionNotesUseCase.java
│   │   │       │
│   │   │       ├── payment/
│   │   │       │   ├── RegisterPaymentUseCase.java
│   │   │       │   ├── GetPaymentUseCase.java
│   │   │       │   ├── ListPaymentsUseCase.java
│   │   │       │   └── GenerateFinancialReportUseCase.java
│   │   │       │
│   │   │       ├── service/
│   │   │       │   ├── CreateServiceUseCase.java
│   │   │       │   ├── UpdateServiceUseCase.java
│   │   │       │   ├── GetServiceUseCase.java
│   │   │       │   └── ListServicesUseCase.java
│   │   │       │
│   │   │       └── schedule/
│   │   │           ├── ConfigureScheduleUseCase.java
│   │   │           ├── CreateScheduleBlockUseCase.java
│   │   │           ├── GetAvailabilityUseCase.java
│   │   │           └── ListSchedulesUseCase.java
│   │   │
│   │   └── out/
│   │       └── clinical/
│   │           ├── PatientRepositoryPort.java
│   │           ├── AppointmentRepositoryPort.java
│   │           ├── SessionNoteRepositoryPort.java
│   │           ├── PaymentRepositoryPort.java
│   │           ├── ServiceRepositoryPort.java
│   │           ├── ScheduleRepositoryPort.java
│   │           ├── ClinicRepositoryPort.java
│   │           └── NotificationPort.java
│   │
│   └── service/
│       └── clinical/
│           ├── PatientService.java
│           ├── AppointmentService.java
│           ├── SessionNoteService.java
│           ├── PaymentService.java
│           ├── ServiceManagementService.java
│           ├── ScheduleService.java
│           ├── AvailabilityChecker.java
│           └── ReminderScheduler.java
│
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/
│   │   │   └── clinical/
│   │   │       ├── PatientEntity.java
│   │   │       ├── AppointmentEntity.java
│   │   │       ├── SessionNoteEntity.java
│   │   │       ├── PaymentEntity.java
│   │   │       ├── ServiceEntity.java
│   │   │       ├── ProfessionalScheduleEntity.java
│   │   │       ├── ScheduleBlockEntity.java
│   │   │       └── ClinicEntity.java
│   │   │
│   │   ├── repository/
│   │   │   └── clinical/
│   │   │       ├── JpaPatientRepository.java
│   │   │       ├── JpaAppointmentRepository.java
│   │   │       ├── JpaSessionNoteRepository.java
│   │   │       ├── JpaPaymentRepository.java
│   │   │       ├── JpaServiceRepository.java
│   │   │       ├── JpaScheduleRepository.java
│   │   │       └── JpaClinicRepository.java
│   │   │
│   │   ├── mapper/
│   │   │   └── clinical/
│   │   │       ├── PatientPersistenceMapper.java
│   │   │       ├── AppointmentPersistenceMapper.java
│   │   │       ├── SessionNotePersistenceMapper.java
│   │   │       ├── PaymentPersistenceMapper.java
│   │   │       ├── ServicePersistenceMapper.java
│   │   │       └── SchedulePersistenceMapper.java
│   │   │
│   │   └── adapter/
│   │       └── clinical/
│   │           ├── PatientRepositoryAdapter.java
│   │           ├── AppointmentRepositoryAdapter.java
│   │           ├── SessionNoteRepositoryAdapter.java
│   │           ├── PaymentRepositoryAdapter.java
│   │           ├── ServiceRepositoryAdapter.java
│   │           └── ScheduleRepositoryAdapter.java
│   │
│   └── scheduler/
│       └── AppointmentReminderScheduler.java
│
└── interfaces/
    └── rest/
        ├── controller/
        │   └── clinical/
        │       ├── PatientController.java
        │       ├── AppointmentController.java
        │       ├── SessionNoteController.java
        │       ├── PaymentController.java
        │       ├── ServiceController.java
        │       ├── ScheduleController.java
        │       └── ClinicController.java
        │
        ├── dto/
        │   └── clinical/
        │       ├── patient/
        │       │   ├── CreatePatientRequest.java
        │       │   ├── UpdatePatientRequest.java
        │       │   ├── PatientResponse.java
        │       │   └── PatientDetailResponse.java
        │       │
        │       ├── appointment/
        │       │   ├── ScheduleAppointmentRequest.java
        │       │   ├── RescheduleAppointmentRequest.java
        │       │   ├── AppointmentResponse.java
        │       │   └── AppointmentDetailResponse.java
        │       │
        │       ├── sessionnote/
        │       │   ├── CreateSessionNoteRequest.java
        │       │   ├── UpdateSessionNoteRequest.java
        │       │   └── SessionNoteResponse.java
        │       │
        │       ├── payment/
        │       │   ├── RegisterPaymentRequest.java
        │       │   ├── PaymentResponse.java
        │       │   └── FinancialReportResponse.java
        │       │
        │       ├── service/
        │       │   ├── CreateServiceRequest.java
        │       │   ├── UpdateServiceRequest.java
        │       │   └── ServiceResponse.java
        │       │
        │       └── schedule/
        │           ├── ConfigureScheduleRequest.java
        │           ├── ScheduleBlockRequest.java
        │           ├── ScheduleResponse.java
        │           └── AvailabilityResponse.java
        │
        └── mapper/
            └── clinical/
                ├── PatientRestMapper.java
                ├── AppointmentRestMapper.java
                ├── SessionNoteRestMapper.java
                ├── PaymentRestMapper.java
                ├── ServiceRestMapper.java
                └── ScheduleRestMapper.java
```

---

## 🗄️ Migraciones de Base de Datos (Flyway)

```
src/main/resources/db/migration/
│
├── V1__create_users_table.sql              [✅ Existente]
├── V2__create_roles_and_permissions.sql    [✅ Existente]
├── V3__create_refresh_tokens_table.sql     [✅ Existente]
├── V4__create_audit_logs_table.sql         [✅ Existente]
├── V5__create_file_metadata_table.sql      [✅ Existente]
│
├── V6__create_patients_table.sql           [🆕 Sprint 1]
├── V7__create_services_table.sql           [🆕 Sprint 3]
├── V8__create_appointments_table.sql       [🆕 Sprint 2]
├── V9__create_session_notes_table.sql      [🆕 Sprint 4]
├── V10__create_payments_table.sql          [🆕 Sprint 5]
├── V11__create_schedules_table.sql         [🆕 Sprint 3]
├── V12__create_clinic_table.sql            [🆕 Sprint 6]
├── V13__insert_clinical_roles.sql          [🆕 Sprint 1]
└── V14__insert_clinical_permissions.sql    [🆕 Sprint 1]
```

---

## 📦 Dependencias Adicionales

```gradle
dependencies {
    // Existentes...
    
    // Scheduler para recordatorios
    implementation 'org.springframework.boot:spring-boot-starter-quartz'
    
    // Para reportes más complejos (opcional)
    // implementation 'net.sf.jasperreports:jasperreports:6.21.0'
}
```

---

## 🎨 Convenciones de Nombres

### Paquetes
```
com.mx.core.domain.model.clinical.*          // Modelos de dominio
com.mx.core.application.service.clinical.*   // Servicios de aplicación
com.mx.core.infrastructure.persistence.entity.clinical.*  // Entidades JPA
com.mx.core.interfaces.rest.controller.clinical.*        // Controladores REST
```

### Clases
```
Patient              // Domain Model
PatientEntity        // JPA Entity
PatientService       // Application Service
PatientController    // REST Controller
PatientResponse      // DTO Response
CreatePatientRequest // DTO Request
```

### Endpoints
```
/api/v1/clinical/patients
/api/v1/clinical/appointments
/api/v1/clinical/session-notes
/api/v1/clinical/payments
/api/v1/clinical/services
/api/v1/clinical/schedules
/api/v1/clinical/clinic
```

---

## 🔐 Permisos a Crear

```sql
-- V14__insert_clinical_permissions.sql

-- PATIENT Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_PATIENT_CREATE', 'Crear pacientes'),
('CLINICAL_PATIENT_READ_OWN', 'Ver pacientes propios'),
('CLINICAL_PATIENT_READ_ALL', 'Ver todos los pacientes'),
('CLINICAL_PATIENT_READ_BASIC', 'Ver info básica de pacientes'),
('CLINICAL_PATIENT_UPDATE_OWN', 'Actualizar pacientes propios'),
('CLINICAL_PATIENT_UPDATE_ALL', 'Actualizar cualquier paciente'),
('CLINICAL_PATIENT_DELETE', 'Eliminar pacientes');

-- APPOINTMENT Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_APPOINTMENT_CREATE', 'Agendar citas'),
('CLINICAL_APPOINTMENT_READ_OWN', 'Ver citas propias'),
('CLINICAL_APPOINTMENT_READ_ALL', 'Ver todas las citas'),
('CLINICAL_APPOINTMENT_UPDATE_OWN', 'Modificar citas propias'),
('CLINICAL_APPOINTMENT_UPDATE_ALL', 'Modificar cualquier cita'),
('CLINICAL_APPOINTMENT_CANCEL_OWN', 'Cancelar citas propias'),
('CLINICAL_APPOINTMENT_CANCEL_ALL', 'Cancelar cualquier cita'),
('CLINICAL_APPOINTMENT_CONFIRM', 'Confirmar asistencia');

-- SESSION NOTE Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_NOTE_CREATE', 'Crear notas de sesión'),
('CLINICAL_NOTE_READ_OWN', 'Ver notas propias'),
('CLINICAL_NOTE_READ_ALL', 'Ver todas las notas'),
('CLINICAL_NOTE_UPDATE_OWN', 'Actualizar notas propias'),
('CLINICAL_NOTE_DELETE', 'Eliminar notas');

-- PAYMENT Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_PAYMENT_CREATE', 'Registrar pagos'),
('CLINICAL_PAYMENT_READ_OWN', 'Ver pagos propios'),
('CLINICAL_PAYMENT_READ_ALL', 'Ver todos los pagos'),
('CLINICAL_PAYMENT_UPDATE', 'Actualizar pagos'),
('CLINICAL_PAYMENT_DELETE', 'Eliminar pagos'),
('CLINICAL_PAYMENT_REPORT', 'Ver reportes financieros');

-- SERVICE Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_SERVICE_CREATE', 'Crear servicios'),
('CLINICAL_SERVICE_READ', 'Ver servicios'),
('CLINICAL_SERVICE_UPDATE', 'Actualizar servicios'),
('CLINICAL_SERVICE_DELETE', 'Eliminar servicios');

-- SCHEDULE Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_SCHEDULE_MANAGE_OWN', 'Gestionar horario propio'),
('CLINICAL_SCHEDULE_MANAGE_ALL', 'Gestionar todos los horarios'),
('CLINICAL_SCHEDULE_VIEW_OWN', 'Ver horario propio'),
('CLINICAL_SCHEDULE_VIEW_ALL', 'Ver todos los horarios');

-- CLINIC Permissions
INSERT INTO permissions (name, description) VALUES 
('CLINICAL_CLINIC_CONFIGURE', 'Configurar consultorio'),
('CLINICAL_CLINIC_VIEW', 'Ver configuración del consultorio');
```

---

## 👥 Roles a Crear

```sql
-- V13__insert_clinical_roles.sql

-- ADMIN Role
INSERT INTO roles (name, description) VALUES 
('ADMIN', 'Administrador del consultorio');

-- Asignar TODOS los permisos a ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN' AND p.name LIKE 'CLINICAL_%';

-- PROFESIONAL Role
INSERT INTO roles (name, description) VALUES 
('PROFESIONAL', 'Profesional de la salud');

-- Asignar permisos a PROFESIONAL
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'PROFESIONAL' AND p.name IN (
    'CLINICAL_PATIENT_CREATE',
    'CLINICAL_PATIENT_READ_OWN',
    'CLINICAL_PATIENT_UPDATE_OWN',
    'CLINICAL_APPOINTMENT_CREATE',
    'CLINICAL_APPOINTMENT_READ_OWN',
    'CLINICAL_APPOINTMENT_UPDATE_OWN',
    'CLINICAL_APPOINTMENT_CANCEL_OWN',
    'CLINICAL_APPOINTMENT_CONFIRM',
    'CLINICAL_NOTE_CREATE',
    'CLINICAL_NOTE_READ_OWN',
    'CLINICAL_NOTE_UPDATE_OWN',
    'CLINICAL_PAYMENT_CREATE',
    'CLINICAL_PAYMENT_READ_OWN',
    'CLINICAL_SERVICE_READ',
    'CLINICAL_SCHEDULE_MANAGE_OWN',
    'CLINICAL_SCHEDULE_VIEW_OWN',
    'CLINICAL_CLINIC_VIEW'
);

-- ASISTENTE Role
INSERT INTO roles (name, description) VALUES 
('ASISTENTE', 'Asistente/Recepcionista');

-- Asignar permisos a ASISTENTE
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ASISTENTE' AND p.name IN (
    'CLINICAL_PATIENT_CREATE',
    'CLINICAL_PATIENT_READ_BASIC',
    'CLINICAL_APPOINTMENT_CREATE',
    'CLINICAL_APPOINTMENT_READ_ALL',
    'CLINICAL_APPOINTMENT_UPDATE_ALL',
    'CLINICAL_APPOINTMENT_CANCEL_ALL',
    'CLINICAL_APPOINTMENT_CONFIRM',
    'CLINICAL_PAYMENT_CREATE',
    'CLINICAL_PAYMENT_READ_ALL',
    'CLINICAL_SERVICE_READ',
    'CLINICAL_SCHEDULE_VIEW_ALL',
    'CLINICAL_CLINIC_VIEW'
);
```

---

## 🧪 Estructura de Tests

```
src/test/java/com/mx/core/
│
├── domain/model/clinical/
│   ├── PatientTest.java
│   ├── AppointmentTest.java
│   └── SessionNoteTest.java
│
├── application/service/clinical/
│   ├── PatientServiceTest.java
│   ├── AppointmentServiceTest.java
│   ├── SessionNoteServiceTest.java
│   ├── PaymentServiceTest.java
│   └── AvailabilityCheckerTest.java
│
├── infrastructure/persistence/adapter/clinical/
│   ├── PatientRepositoryAdapterTest.java
│   ├── AppointmentRepositoryAdapterTest.java
│   └── SessionNoteRepositoryAdapterTest.java
│
└── interfaces/rest/controller/clinical/
    ├── PatientControllerTest.java
    ├── AppointmentControllerTest.java
    ├── SessionNoteControllerTest.java
    ├── PatientControllerIntegrationTest.java
    └── AppointmentControllerIntegrationTest.java
```

---

## 📊 Métricas y Observabilidad

### Métricas Personalizadas a Agregar

```java
// Métricas de negocio
- clinical.appointments.scheduled.count
- clinical.appointments.cancelled.count
- clinical.appointments.completed.count
- clinical.appointments.no_show.count
- clinical.patients.registered.count
- clinical.payments.total.amount
- clinical.session_notes.created.count

// Métricas de rendimiento
- clinical.appointment.scheduling.time
- clinical.patient.creation.time
- clinical.availability.check.time
```

### Logs Importantes

```java
// Acceso a notas clínicas (seguridad)
log.info("Session note accessed", 
    MDC: {userId, noteId, patientId, action})

// Modificación de citas
log.info("Appointment modified",
    MDC: {userId, appointmentId, oldDate, newDate, action})

// Pagos registrados
log.info("Payment registered",
    MDC: {userId, patientId, amount, method})
```

---

## 🔄 Próximos Pasos

1. ✅ **Estructura definida**
2. 📝 **Crear issues en GitHub** para Sprint 1
3. 🏗️ **Implementar migraciones** V6 y V13-V14
4. 👤 **Crear modelo Patient** (domain)
5. 🔧 **Implementar PatientService**
6. 🌐 **Crear PatientController**
7. 🧪 **Tests completos**

---

**Listo para comenzar desarrollo 🚀**
