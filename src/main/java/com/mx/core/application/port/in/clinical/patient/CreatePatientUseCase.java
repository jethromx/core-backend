package com.mx.core.application.port.in.clinical.patient;

import java.time.LocalDate;
import java.util.UUID;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.domain.valueobject.clinical.Gender;

/**
 * Use Case: Crear un nuevo paciente.
 * Actor: ASISTENTE o PROFESIONAL
 */
public interface CreatePatientUseCase {
    Patient create(CreatePatientCommand command);
    
    /**
     * Command para crear paciente.
     */
    record CreatePatientCommand(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        String phone,
        String email,
        Address address,
        EmergencyContact emergencyContact,
        String allergies,
        String medicalConditions,
        String chiefComplaint,
        UUID assignedProfessionalId,
        String generalNotes,
        UUID createdBy
    ) {}
}
