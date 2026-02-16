-- V6: Crear tabla de pacientes para Clinical CRM
-- Fecha: 2026-02-16
-- Descripción: Tabla patients con información básica, contacto, emergencia y asignación a profesional

CREATE TABLE patients (
    -- Identificación
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Datos personales básicos
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    
    -- Contacto
    phone VARCHAR(20),
    email VARCHAR(100),
    
    -- Dirección (embedded)
    address_street VARCHAR(200),
    address_city VARCHAR(100),
    address_state VARCHAR(100),
    address_postal_code VARCHAR(20),
    address_country VARCHAR(100),
    
    -- Contacto de emergencia (embedded)
    emergency_contact_name VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    emergency_contact_relationship VARCHAR(100),
    
    -- Datos clínicos opcionales (para el alta)
    allergies TEXT,
    medical_conditions TEXT,
    chief_complaint TEXT, -- Motivo de consulta
    
    -- Asignación y estado
    assigned_professional_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    
    -- Notas generales (NO clínicas - visible para asistentes)
    general_notes TEXT,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID NOT NULL,
    
    -- Constraints
    CONSTRAINT fk_assigned_professional 
        FOREIGN KEY (assigned_professional_id) 
        REFERENCES users(id) 
        ON DELETE RESTRICT,
    
    CONSTRAINT fk_created_by 
        FOREIGN KEY (created_by) 
        REFERENCES users(id) 
        ON DELETE RESTRICT,
    
    CONSTRAINT chk_status 
        CHECK (status IN ('ACTIVE', 'INACTIVE')),
    
    CONSTRAINT chk_gender 
        CHECK (gender IN ('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY')),
    
    CONSTRAINT chk_date_of_birth 
        CHECK (date_of_birth <= CURRENT_DATE)
);

-- Índices para optimizar búsquedas comunes
CREATE INDEX idx_patients_assigned_professional 
    ON patients(assigned_professional_id);

CREATE INDEX idx_patients_status 
    ON patients(status);

CREATE INDEX idx_patients_last_name 
    ON patients(last_name);

CREATE INDEX idx_patients_created_at 
    ON patients(created_at DESC);

CREATE INDEX idx_patients_full_name 
    ON patients(first_name, last_name);

-- Índice para búsqueda de texto
CREATE INDEX idx_patients_search 
    ON patients USING gin(to_tsvector('spanish', 
        first_name || ' ' || last_name || ' ' || COALESCE(email, '') || ' ' || COALESCE(phone, '')));

-- Comentarios para documentación
COMMENT ON TABLE patients IS 'Pacientes del consultorio con información básica y de contacto';
COMMENT ON COLUMN patients.assigned_professional_id IS 'Profesional de salud asignado al paciente';
COMMENT ON COLUMN patients.status IS 'Estado del paciente: ACTIVE (activo), INACTIVE (inactivo)';
COMMENT ON COLUMN patients.chief_complaint IS 'Motivo inicial de consulta al registrarse';
COMMENT ON COLUMN patients.allergies IS 'Alergias conocidas del paciente';
COMMENT ON COLUMN patients.medical_conditions IS 'Condiciones médicas preexistentes';
COMMENT ON COLUMN patients.general_notes IS 'Notas generales NO clínicas (visible para asistentes)';
