package com.mx.core.interfaces.rest.controller.clinical;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.port.in.clinical.patient.CreatePatientUseCase;
import com.mx.core.application.port.in.clinical.patient.CreatePatientUseCase.CreatePatientCommand;
import com.mx.core.application.port.in.clinical.patient.GetPatientUseCase;
import com.mx.core.application.port.in.clinical.patient.ListPatientsUseCase;
import com.mx.core.application.port.in.clinical.patient.ListPatientsUseCase.ListPatientsQuery;
import com.mx.core.application.port.in.clinical.patient.UpdatePatientUseCase;
import com.mx.core.application.port.in.clinical.patient.UpdatePatientUseCase.UpdatePatientCommand;
import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.PatientStatus;
import com.mx.core.interfaces.rest.dto.clinical.patient.CreatePatientRequest;
import com.mx.core.interfaces.rest.dto.clinical.patient.PatientResponse;
import com.mx.core.interfaces.rest.dto.clinical.patient.UpdatePatientRequest;
import com.mx.core.interfaces.rest.mapper.clinical.PatientRestMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Controlador REST para gestión de pacientes.
 * 
 * Permisos:
 * - CLINICAL_PATIENT_CREATE: Crear pacientes (PROFESIONAL, ASISTENTE, ADMIN)
 * - CLINICAL_PATIENT_READ_OWN: Ver pacientes propios (PROFESIONAL)
 * - CLINICAL_PATIENT_READ_ALL: Ver todos los pacientes (ADMIN)
 * - CLINICAL_PATIENT_READ_BASIC: Ver info básica (ASISTENTE)
 * - CLINICAL_PATIENT_UPDATE_OWN: Actualizar pacientes propios (PROFESIONAL)
 * - CLINICAL_PATIENT_UPDATE_ALL: Actualizar cualquier paciente (ADMIN)
 */
@RestController
@RequestMapping("/api/v1/clinical/patients")
@Tag(name = "Patients", description = "Patient management endpoints")
public class PatientController {
    
    private static final Logger log = LoggerFactory.getLogger(PatientController.class);
    
    private final CreatePatientUseCase createPatientUseCase;
    private final UpdatePatientUseCase updatePatientUseCase;
    private final GetPatientUseCase getPatientUseCase;
    private final ListPatientsUseCase listPatientsUseCase;
    private final PatientRestMapper mapper;
    
    public PatientController(
        CreatePatientUseCase createPatientUseCase,
        UpdatePatientUseCase updatePatientUseCase,
        GetPatientUseCase getPatientUseCase,
        ListPatientsUseCase listPatientsUseCase,
        PatientRestMapper mapper
    ) {
        this.createPatientUseCase = createPatientUseCase;
        this.updatePatientUseCase = updatePatientUseCase;
        this.getPatientUseCase = getPatientUseCase;
        this.listPatientsUseCase = listPatientsUseCase;
        this.mapper = mapper;
    }
    
    @PostMapping
    @PreAuthorize("hasAuthority('CLINICAL_PATIENT_CREATE')")
    @Operation(summary = "Create new patient", description = "Register a new patient in the system")
    public ResponseEntity<PatientResponse> createPatient(
        @Valid @RequestBody CreatePatientRequest request
    ) {
        UUID currentUserId = getCurrentUserId();
        log.info("Creating patient: {} {} by user {}", 
            request.firstName(), request.lastName(), currentUserId);
        
        CreatePatientCommand command = new CreatePatientCommand(
            request.firstName(),
            request.lastName(),
            request.dateOfBirth(),
            request.gender(),
            request.phone(),
            request.email(),
            mapper.toAddress(request.address()),
            mapper.toEmergencyContact(request.emergencyContact()),
            request.allergies(),
            request.medicalConditions(),
            request.chiefComplaint(),
            request.assignedProfessionalId(),
            request.generalNotes(),
            currentUserId
        );
        
        Patient patient = createPatientUseCase.create(command);
        PatientResponse response = mapper.toResponse(patient);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyAuthority('CLINICAL_PATIENT_READ_OWN', 'CLINICAL_PATIENT_READ_ALL', 'CLINICAL_PATIENT_READ_BASIC')")
    @Operation(summary = "List patients", description = "List patients with optional filters")
    public ResponseEntity<Page<PatientResponse>> listPatients(
        @RequestParam(required = false) UUID professionalId,
        @RequestParam(required = false) PatientStatus status,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        UUID currentUserId = getCurrentUserId();
        boolean canReadAll = hasAuthority("CLINICAL_PATIENT_READ_ALL") || 
                            hasAuthority("CLINICAL_PATIENT_READ_BASIC");
        
        // Si no es ADMIN/ASISTENTE, solo puede ver sus propios pacientes
        if (!canReadAll) {
            professionalId = currentUserId;
        }
        
        log.info("Listing patients for user {} with filters: professionalId={}, status={}, search={}", 
            currentUserId, professionalId, status, search);
        
        ListPatientsQuery query = new ListPatientsQuery(
            professionalId, status, search, pageable
        );
        
        Page<Patient> patients = listPatientsUseCase.list(query);
        Page<PatientResponse> response = patients.map(mapper::toResponse);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CLINICAL_PATIENT_READ_OWN', 'CLINICAL_PATIENT_READ_ALL', 'CLINICAL_PATIENT_READ_BASIC')")
    @Operation(summary = "Get patient by ID", description = "Get detailed information of a patient")
    public ResponseEntity<PatientResponse> getPatient(@PathVariable UUID id) {
        UUID currentUserId = getCurrentUserId();
        log.info("Getting patient {} by user {}", id, currentUserId);
        
        Patient patient = getPatientUseCase.getById(id, currentUserId);
        
        // Validar acceso si es PROFESIONAL
        if (!hasAuthority("CLINICAL_PATIENT_READ_ALL") && 
            !hasAuthority("CLINICAL_PATIENT_READ_BASIC")) {
            if (!patient.isAssignedTo(currentUserId)) {
                log.warn("User {} tried to access patient {} not assigned to them", 
                    currentUserId, id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        
        PatientResponse response = mapper.toResponse(patient);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CLINICAL_PATIENT_UPDATE_OWN', 'CLINICAL_PATIENT_UPDATE_ALL')")
    @Operation(summary = "Update patient", description = "Update patient information")
    public ResponseEntity<PatientResponse> updatePatient(
        @PathVariable UUID id,
        @Valid @RequestBody UpdatePatientRequest request
    ) {
        UUID currentUserId = getCurrentUserId();
        log.info("Updating patient {} by user {}", id, currentUserId);
        
        // Validar acceso si es PROFESIONAL
        if (!hasAuthority("CLINICAL_PATIENT_UPDATE_ALL")) {
            Patient existing = getPatientUseCase.getById(id, currentUserId);
            if (!existing.isAssignedTo(currentUserId)) {
                log.warn("User {} tried to update patient {} not assigned to them", 
                    currentUserId, id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        
        UpdatePatientCommand command = new UpdatePatientCommand(
            id,
            request.phone(),
            request.email(),
            mapper.toAddress(request.address()),
            mapper.toEmergencyContact(request.emergencyContact()),
            request.allergies(),
            request.medicalConditions(),
            request.generalNotes(),
            currentUserId
        );
        
        Patient patient = updatePatientUseCase.update(command);
        PatientResponse response = mapper.toResponse(patient);
        
        return ResponseEntity.ok(response);
    }
    
    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // TODO: Extraer el user ID del authentication principal
        // Por ahora retornamos un UUID mock
        return UUID.randomUUID();
    }
    
    private boolean hasAuthority(String authority) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals(authority));
    }
}
