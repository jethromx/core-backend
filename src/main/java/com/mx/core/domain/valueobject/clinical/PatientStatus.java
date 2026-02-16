package com.mx.core.domain.valueobject.clinical;

/**
 * Estado del paciente en el sistema.
 */
public enum PatientStatus {
    /**
     * Paciente activo - Puede agendar citas y recibir atención.
     */
    ACTIVE,
    
    /**
     * Paciente inactivo - No puede agendar nuevas citas.
     * Se usa cuando un paciente ya no requiere seguimiento.
     */
    INACTIVE
}
