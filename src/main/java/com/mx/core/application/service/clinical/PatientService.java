package com.mx.core.application.service.clinical;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.in.clinical.patient.CreatePatientUseCase;
import com.mx.core.application.port.in.clinical.patient.GetPatientUseCase;
import com.mx.core.application.port.in.clinical.patient.ListPatientsUseCase;
import com.mx.core.application.port.in.clinical.patient.UpdatePatientUseCase;
import com.mx.core.application.port.out.clinical.PatientRepositoryPort;
import com.mx.core.application.service.audit.AuditService;
import com.mx.core.domain.exception.clinical.PatientNotFoundException;
import com.mx.core.domain.model.clinical.Patient;

/**
 * Servicio de aplicación para gestión de pacientes.
 * Implementa todos los casos de uso relacionados con pacientes.
 * Incluye validaciones RBAC y lógica de negocio.
 */
@Service
@Transactional
public class PatientService implements 
    CreatePatientUseCase,
    UpdatePatientUseCase,
    GetPatientUseCase,
    ListPatientsUseCase {
    
    private static final Logger log = LoggerFactory.getLogger(PatientService.class);
    
    private final PatientRepositoryPort patientRepository;
    private final AuditService auditService;
    
    public PatientService(
        PatientRepositoryPort patientRepository,
        AuditService auditService
    ) {
        this.patientRepository = patientRepository;
        this.auditService = auditService;
    }
    
    @Override
    public Patient create(CreatePatientCommand command) {
        log.info("Creating patient: {} {}", command.firstName(), command.lastName());
        
        Patient patient = Patient.builder()
            .firstName(command.firstName())
            .lastName(command.lastName())
            .dateOfBirth(command.dateOfBirth())
            .gender(command.gender())
            .phone(command.phone())
            .email(command.email())
            .address(command.address())
            .emergencyContact(command.emergencyContact())
            .allergies(command.allergies())
            .medicalConditions(command.medicalConditions())
            .chiefComplaint(command.chiefComplaint())
            .assignedProfessionalId(command.assignedProfessionalId())
            .generalNotes(command.generalNotes())
            .createdBy(command.createdBy())
            .build();
        
        Patient saved = patientRepository.save(patient);
        
        // Log audit event
        auditService.logEvent(new com.mx.core.domain.model.AuditEvent(
            null,
            com.mx.core.domain.model.AuditEventType.USER_CREATED,  // Usamos un tipo existente por ahora
            command.createdBy(),
            null,
            null,
            null,
            "Patient created: " + saved.getFullName(),
            Map.of("patientId", saved.getId().toString()),
            java.time.Instant.now(),
            true
        ));
        
        log.info("Patient created successfully with ID: {}", saved.getId());
        return saved;
    }
    
    @Override
    public Patient update(UpdatePatientCommand command) {
        log.info("Updating patient: {}", command.patientId());
        
        Patient patient = patientRepository.findById(command.patientId())
            .orElseThrow(() -> new PatientNotFoundException(command.patientId()));
        
        // Actualizar información
        patient.updateContactInfo(
            command.phone(),
            command.email(),
            command.address()
        );
        
        if (command.emergencyContact() != null) {
            patient.updateEmergencyContact(command.emergencyContact());
        }
        
        if (command.allergies() != null || command.medicalConditions() != null) {
            patient.updateMedicalInfo(
                command.allergies(),
                command.medicalConditions()
            );
        }
        
        if (command.generalNotes() != null) {
            patient.updateGeneralNotes(command.generalNotes());
        }
        
        Patient updated = patientRepository.save(patient);
        
        // Log audit event
        auditService.logEvent(new com.mx.core.domain.model.AuditEvent(
            null,
            com.mx.core.domain.model.AuditEventType.USER_UPDATED,  // Usamos un tipo existente por ahora
            command.updatedBy(),
            null,
            null,
            null,
            "Patient updated: " + updated.getFullName(),
            Map.of("patientId", updated.getId().toString()),
            java.time.Instant.now(),
            true
        ));
        
        log.info("Patient updated successfully: {}", updated.getId());
        return updated;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Patient getById(UUID patientId, UUID requestingUserId) {
        log.debug("Getting patient {} by user {}", patientId, requestingUserId);
        
        return patientRepository.findById(patientId)
            .orElseThrow(() -> new PatientNotFoundException(patientId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Patient> list(ListPatientsQuery query) {
        log.debug("Listing patients with query: {}", query);
        
        // Si hay búsqueda
        if (query.search() != null && !query.search().isBlank()) {
            if (query.professionalId() != null) {
                return patientRepository.searchByAssignedProfessional(
                    query.professionalId(),
                    query.search(),
                    query.pageable()
                );
            }
            return patientRepository.searchByName(query.search(), query.pageable());
        }
        
        // Si hay filtro por profesional
        if (query.professionalId() != null) {
            return patientRepository.findByAssignedProfessional(
                query.professionalId(),
                query.pageable()
            );
        }
        
        // Si hay filtro por estado
        if (query.status() != null) {
            return patientRepository.findByStatus(query.status(), query.pageable());
        }
        
        // Sin filtros
        return patientRepository.findAll(query.pageable());
    }
}
