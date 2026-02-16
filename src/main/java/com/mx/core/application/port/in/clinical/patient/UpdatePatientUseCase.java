package com.mx.core.application.port.in.clinical.patient;

import java.util.UUID;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;

/**
 * Use Case: Actualizar información de un paciente.
 * Actor: PROFESIONAL (solo sus pacientes) o ADMIN
 */
public interface UpdatePatientUseCase {
    Patient update(UpdatePatientCommand command);
    
    /**
     * Command para actualizar paciente.
     */
    record UpdatePatientCommand(
        UUID patientId,
        String phone,
        String email,
        Address address,
        EmergencyContact emergencyContact,
        String allergies,
        String medicalConditions,
        String generalNotes,
        UUID updatedBy
    ) {}
}
