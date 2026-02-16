package com.mx.core.domain.exception.clinical;

import java.util.UUID;

/**
 * Excepción lanzada cuando no se encuentra un paciente.
 */
public class PatientNotFoundException extends RuntimeException {
    
    public PatientNotFoundException(String message) {
        super(message);
    }
    
    public PatientNotFoundException(UUID patientId) {
        super("Patient not found with ID: " + patientId);
    }
}
