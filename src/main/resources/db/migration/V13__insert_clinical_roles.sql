-- V13: Crear roles clínicos
-- Fecha: 2026-02-16
-- Descripción: Roles específicos para el Clinical CRM (ADMIN, PROFESIONAL, ASISTENTE)

-- Insertar roles clínicos
-- Nota: Si los roles ya existen, esta migración debe ajustarse según sea necesario

-- ADMIN: Dueño del consultorio con control total
INSERT INTO roles (id, name, description, created_at, updated_at) 
VALUES (
    gen_random_uuid(),
    'ADMIN',
    'Administrador del consultorio - Configura servicios, usuarios, ve reportes, controla todo',
    NOW(),
    NOW()
) ON CONFLICT (name) DO NOTHING;

-- PROFESIONAL: Médico, psicólogo, nutriólogo, etc.
INSERT INTO roles (id, name, description, created_at, updated_at) 
VALUES (
    gen_random_uuid(),
    'PROFESIONAL',
    'Profesional de la salud - Gestiona sus pacientes y citas, genera notas, ve pagos relacionados',
    NOW(),
    NOW()
) ON CONFLICT (name) DO NOTHING;

-- ASISTENTE: Recepcionista
INSERT INTO roles (id, name, description, created_at, updated_at) 
VALUES (
    gen_random_uuid(),
    'ASISTENTE',
    'Asistente/Recepcionista - Agenda citas, confirma asistencia, registra pagos, NO ve notas sensibles',
    NOW(),
    NOW()
) ON CONFLICT (name) DO NOTHING;
