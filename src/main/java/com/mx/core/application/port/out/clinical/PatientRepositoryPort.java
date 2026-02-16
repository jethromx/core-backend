package com.mx.core.application.port.out.clinical;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

/**
 * Puerto de salida para persistencia de pacientes.
 */
public interface PatientRepositoryPort {
    
    Patient save(Patient patient);
    
    Optional<Patient> findById(UUID id);
    
    Page<Patient> findAll(Pageable pageable);
    
    Page<Patient> findByAssignedProfessional(UUID professionalId, Pageable pageable);
    
    Page<Patient> findByStatus(PatientStatus status, Pageable pageable);
    
    Page<Patient> searchByName(String searchTerm, Pageable pageable);
    
    Page<Patient> searchByAssignedProfessional(UUID professionalId, String searchTerm, Pageable pageable);
    
    boolean existsById(UUID id);
    
    void deleteById(UUID id);
}
