package com.mx.core.infrastructure.persistence.repository.clinical;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mx.core.domain.valueobject.clinical.PatientStatus;
import com.mx.core.infrastructure.persistence.entity.clinical.PatientEntity;

/**
 * Repositorio JPA para pacientes.
 */
@Repository
public interface JpaPatientRepository extends JpaRepository<PatientEntity, UUID> {
    
    Page<PatientEntity> findByAssignedProfessionalId(UUID professionalId, Pageable pageable);
    
    Page<PatientEntity> findByStatus(PatientStatus status, Pageable pageable);
    
    @Query("SELECT p FROM PatientEntity p WHERE " +
           "LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.phone) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<PatientEntity> searchByName(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT p FROM PatientEntity p WHERE " +
           "p.assignedProfessionalId = :professionalId AND " +
           "(LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<PatientEntity> searchByAssignedProfessional(
        @Param("professionalId") UUID professionalId,
        @Param("search") String search,
        Pageable pageable
    );
}
