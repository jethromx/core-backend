package com.mx.core.infrastructure.persistence.adapter.clinical;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.clinical.PatientRepositoryPort;
import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.PatientStatus;
import com.mx.core.infrastructure.persistence.entity.clinical.PatientEntity;
import com.mx.core.infrastructure.persistence.mapper.clinical.PatientPersistenceMapper;
import com.mx.core.infrastructure.persistence.repository.clinical.JpaPatientRepository;

/**
 * Adaptador de persistencia para pacientes.
 * Implementa el puerto PatientRepositoryPort usando JPA.
 */
@Component
public class PatientRepositoryAdapter implements PatientRepositoryPort {
    
    private final JpaPatientRepository jpaRepository;
    private final PatientPersistenceMapper mapper;
    
    public PatientRepositoryAdapter(
        JpaPatientRepository jpaRepository,
        PatientPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }
    
    @Override
    public Patient save(Patient patient) {
        PatientEntity entity = mapper.toEntity(patient);
        PatientEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<Patient> findById(UUID id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }
    
    @Override
    public Page<Patient> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable)
            .map(mapper::toDomain);
    }
    
    @Override
    public Page<Patient> findByAssignedProfessional(UUID professionalId, Pageable pageable) {
        return jpaRepository.findByAssignedProfessionalId(professionalId, pageable)
            .map(mapper::toDomain);
    }
    
    @Override
    public Page<Patient> findByStatus(PatientStatus status, Pageable pageable) {
        return jpaRepository.findByStatus(status, pageable)
            .map(mapper::toDomain);
    }
    
    @Override
    public Page<Patient> searchByName(String searchTerm, Pageable pageable) {
        return jpaRepository.searchByName(searchTerm, pageable)
            .map(mapper::toDomain);
    }
    
    @Override
    public Page<Patient> searchByAssignedProfessional(UUID professionalId, String searchTerm, Pageable pageable) {
        return jpaRepository.searchByAssignedProfessional(professionalId, searchTerm, pageable)
            .map(mapper::toDomain);
    }
    
    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
    
    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
