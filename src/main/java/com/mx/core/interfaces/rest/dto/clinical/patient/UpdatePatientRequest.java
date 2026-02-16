package com.mx.core.interfaces.rest.dto.clinical.patient;

import jakarta.validation.constraints.Email;

/**
 * Request para actualizar un paciente existente.
 */
public record UpdatePatientRequest(
    String phone,
    
    @Email(message = "Invalid email format")
    String email,
    
    AddressDto address,
    
    EmergencyContactDto emergencyContact,
    
    String allergies,
    
    String medicalConditions,
    
    String generalNotes
) {}
