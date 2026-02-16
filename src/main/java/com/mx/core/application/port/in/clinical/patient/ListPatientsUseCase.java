package com.mx.core.application.port.in.clinical.patient;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

/**
 * Use Case: Listar pacientes con filtros.
 * Actor: PROFESIONAL (solo sus pacientes), ASISTENTE (todos), ADMIN (todos)
 */
public interface ListPatientsUseCase {
    Page<Patient> list(ListPatientsQuery query);
    
    /**
     * Query para listar pacientes con filtros.
     */
    record ListPatientsQuery(
        UUID professionalId,  // null para ADMIN/ASISTENTE = todos
        PatientStatus status,
        String search,        // búsqueda en nombre, email, teléfono
        Pageable pageable
    ) {}
}
