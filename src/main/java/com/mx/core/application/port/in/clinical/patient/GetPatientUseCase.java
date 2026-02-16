package com.mx.core.application.port.in.clinical.patient;

import java.util.UUID;

import com.mx.core.domain.model.clinical.Patient;

/**
 * Use Case: Obtener detalle de un paciente.
 * Actor: PROFESIONAL (solo sus pacientes), ASISTENTE (info básica), ADMIN (todos)
 */
public interface GetPatientUseCase {
    Patient getById(UUID patientId, UUID requestingUserId);
}
