-- V14: Crear permisos clínicos y asignarlos a roles
-- Fecha: 2026-02-16
-- Descripción: Permisos específicos para el Clinical CRM con matriz RBAC

-- ============================================
-- PATIENT PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_PATIENT_CREATE', 'Crear pacientes', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_READ_OWN', 'Ver pacientes propios (asignados)', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_READ_ALL', 'Ver todos los pacientes del consultorio', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_READ_BASIC', 'Ver información básica de pacientes (sin historia clínica sensible)', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_UPDATE_OWN', 'Actualizar pacientes propios', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_UPDATE_ALL', 'Actualizar cualquier paciente', NOW()),
(gen_random_uuid(), 'CLINICAL_PATIENT_DELETE', 'Eliminar pacientes', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- APPOINTMENT PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_CREATE', 'Agendar citas', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_READ_OWN', 'Ver citas propias', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_READ_ALL', 'Ver todas las citas', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_UPDATE_OWN', 'Modificar citas propias', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_UPDATE_ALL', 'Modificar cualquier cita', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_CANCEL_OWN', 'Cancelar citas propias', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_CANCEL_ALL', 'Cancelar cualquier cita', NOW()),
(gen_random_uuid(), 'CLINICAL_APPOINTMENT_CONFIRM', 'Confirmar asistencia de pacientes', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- SESSION NOTE PERMISSIONS (Sensible)
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_NOTE_CREATE', 'Crear notas de sesión clínicas', NOW()),
(gen_random_uuid(), 'CLINICAL_NOTE_READ_OWN', 'Ver notas propias', NOW()),
(gen_random_uuid(), 'CLINICAL_NOTE_READ_ALL', 'Ver todas las notas (admin)', NOW()),
(gen_random_uuid(), 'CLINICAL_NOTE_UPDATE_OWN', 'Actualizar notas propias', NOW()),
(gen_random_uuid(), 'CLINICAL_NOTE_DELETE', 'Eliminar notas', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- PAYMENT PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_PAYMENT_CREATE', 'Registrar pagos', NOW()),
(gen_random_uuid(), 'CLINICAL_PAYMENT_READ_OWN', 'Ver pagos propios', NOW()),
(gen_random_uuid(), 'CLINICAL_PAYMENT_READ_ALL', 'Ver todos los pagos', NOW()),
(gen_random_uuid(), 'CLINICAL_PAYMENT_UPDATE', 'Actualizar pagos', NOW()),
(gen_random_uuid(), 'CLINICAL_PAYMENT_DELETE', 'Eliminar pagos', NOW()),
(gen_random_uuid(), 'CLINICAL_PAYMENT_REPORT', 'Ver reportes financieros', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- SERVICE PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_SERVICE_CREATE', 'Crear servicios', NOW()),
(gen_random_uuid(), 'CLINICAL_SERVICE_READ', 'Ver servicios', NOW()),
(gen_random_uuid(), 'CLINICAL_SERVICE_UPDATE', 'Actualizar servicios', NOW()),
(gen_random_uuid(), 'CLINICAL_SERVICE_DELETE', 'Eliminar servicios', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- SCHEDULE PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_SCHEDULE_MANAGE_OWN', 'Gestionar horario propio', NOW()),
(gen_random_uuid(), 'CLINICAL_SCHEDULE_MANAGE_ALL', 'Gestionar todos los horarios', NOW()),
(gen_random_uuid(), 'CLINICAL_SCHEDULE_VIEW_OWN', 'Ver horario propio', NOW()),
(gen_random_uuid(), 'CLINICAL_SCHEDULE_VIEW_ALL', 'Ver todos los horarios', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- CLINIC PERMISSIONS
-- ============================================
INSERT INTO permissions (id, name, description, created_at) VALUES 
(gen_random_uuid(), 'CLINICAL_CLINIC_CONFIGURE', 'Configurar consultorio', NOW()),
(gen_random_uuid(), 'CLINICAL_CLINIC_VIEW', 'Ver configuración del consultorio', NOW())
ON CONFLICT (name) DO NOTHING;

-- ============================================
-- ASIGNAR PERMISOS A ROL: ADMIN
-- ============================================
-- ADMIN tiene TODOS los permisos
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN' 
  AND p.name LIKE 'CLINICAL_%'
ON CONFLICT DO NOTHING;

-- ============================================
-- ASIGNAR PERMISOS A ROL: PROFESIONAL
-- ============================================
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'PROFESIONAL' 
  AND p.name IN (
    -- Patients: solo los suyos
    'CLINICAL_PATIENT_CREATE',
    'CLINICAL_PATIENT_READ_OWN',
    'CLINICAL_PATIENT_UPDATE_OWN',
    
    -- Appointments: gestiona las suyas
    'CLINICAL_APPOINTMENT_CREATE',
    'CLINICAL_APPOINTMENT_READ_OWN',
    'CLINICAL_APPOINTMENT_UPDATE_OWN',
    'CLINICAL_APPOINTMENT_CANCEL_OWN',
    'CLINICAL_APPOINTMENT_CONFIRM',
    
    -- Notes: crear y ver sus notas (MUY IMPORTANTE)
    'CLINICAL_NOTE_CREATE',
    'CLINICAL_NOTE_READ_OWN',
    'CLINICAL_NOTE_UPDATE_OWN',
    
    -- Payments: sus pagos
    'CLINICAL_PAYMENT_CREATE',
    'CLINICAL_PAYMENT_READ_OWN',
    
    -- Services: solo lectura
    'CLINICAL_SERVICE_READ',
    
    -- Schedule: gestiona su horario
    'CLINICAL_SCHEDULE_MANAGE_OWN',
    'CLINICAL_SCHEDULE_VIEW_OWN',
    
    -- Clinic: solo lectura
    'CLINICAL_CLINIC_VIEW'
  )
ON CONFLICT DO NOTHING;

-- ============================================
-- ASIGNAR PERMISOS A ROL: ASISTENTE
-- ============================================
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ASISTENTE' 
  AND p.name IN (
    -- Patients: crear y ver info básica (NO historia clínica)
    'CLINICAL_PATIENT_CREATE',
    'CLINICAL_PATIENT_READ_BASIC',
    
    -- Appointments: gestión completa de agenda
    'CLINICAL_APPOINTMENT_CREATE',
    'CLINICAL_APPOINTMENT_READ_ALL',
    'CLINICAL_APPOINTMENT_UPDATE_ALL',
    'CLINICAL_APPOINTMENT_CANCEL_ALL',
    'CLINICAL_APPOINTMENT_CONFIRM',
    
    -- NO TIENE ACCESO A NOTAS CLÍNICAS
    
    -- Payments: registra pagos
    'CLINICAL_PAYMENT_CREATE',
    'CLINICAL_PAYMENT_READ_ALL',
    
    -- Services: solo lectura
    'CLINICAL_SERVICE_READ',
    
    -- Schedule: ver horarios de todos
    'CLINICAL_SCHEDULE_VIEW_ALL',
    
    -- Clinic: solo lectura
    'CLINICAL_CLINIC_VIEW'
  )
ON CONFLICT DO NOTHING;

-- ============================================
-- VERIFICACIÓN
-- ============================================
-- Uncomment para verificar la asignación de permisos:
-- SELECT r.name as role, COUNT(rp.permission_id) as permissions_count
-- FROM roles r
-- LEFT JOIN role_permissions rp ON r.id = rp.role_id
-- LEFT JOIN permissions p ON rp.permission_id = p.id
-- WHERE p.name LIKE 'CLINICAL_%'
-- GROUP BY r.name
-- ORDER BY r.name;
