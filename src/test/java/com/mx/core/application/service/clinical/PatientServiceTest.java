package com.mx.core.application.service.clinical;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mx.core.application.port.in.clinical.patient.CreatePatientUseCase.CreatePatientCommand;
import com.mx.core.application.port.in.clinical.patient.UpdatePatientUseCase.UpdatePatientCommand;
import com.mx.core.application.port.out.clinical.PatientRepositoryPort;
import com.mx.core.application.service.audit.AuditService;
import com.mx.core.domain.exception.clinical.PatientNotFoundException;
import com.mx.core.domain.model.clinical.Patient;
import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.domain.valueobject.clinical.Gender;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    
    @Mock
    private PatientRepositoryPort patientRepository;
    
    @Mock
    private AuditService auditService;
    
    @InjectMocks
    private PatientService patientService;
    
    private UUID professionalId;
    private UUID userId;
    
    @BeforeEach
    void setUp() {
        professionalId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }
    
    @Test
    void shouldCreatePatientSuccessfully() {
        // Given
        CreatePatientCommand command = new CreatePatientCommand(
            "John", "Doe", LocalDate.of(1990, 1, 1), Gender.MALE,
            "555-1234", "john@example.com",
            Address.empty(), EmergencyContact.empty(),
            null, null, "Check-up",
            professionalId, null, userId
        );
        
        Patient savedPatient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName(command.firstName())
            .lastName(command.lastName())
            .dateOfBirth(command.dateOfBirth())
            .gender(command.gender())
            .phone(command.phone())
            .email(command.email())
            .assignedProfessionalId(command.assignedProfessionalId())
            .status(PatientStatus.ACTIVE)
            .createdBy(userId)
            .build();
        
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);
        
        // When
        Patient result = patientService.create(command);
        
        // Then
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(auditService, times(1)).logEvent(any());
    }
    
    @Test
    void shouldUpdatePatientSuccessfully() {
        // Given
        UUID patientId = UUID.randomUUID();
        Patient existingPatient = Patient.builder()
            .id(patientId)
            .firstName("John")
            .lastName("Doe")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.MALE)
            .assignedProfessionalId(professionalId)
            .status(PatientStatus.ACTIVE)
            .createdBy(userId)
            .build();
        
        UpdatePatientCommand command = new UpdatePatientCommand(
            patientId, "555-9999", "newemail@example.com",
            Address.empty(), EmergencyContact.empty(),
            "Penicillin", null, "Updated notes", userId
        );
        
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));
        when(patientRepository.save(any(Patient.class))).thenReturn(existingPatient);
        
        // When
        Patient result = patientService.update(command);
        
        // Then
        assertNotNull(result);
        verify(patientRepository, times(1)).findById(patientId);
        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(auditService, times(1)).logEvent(any());
    }
    
    @Test
    void shouldThrowExceptionWhenPatientNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(patientRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        
        // When/Then
        assertThrows(PatientNotFoundException.class, () -> {
            patientService.getById(nonExistentId, userId);
        });
    }
    
    @Test
    void shouldGetPatientByIdSuccessfully() {
        // Given
        UUID patientId = UUID.randomUUID();
        Patient patient = Patient.builder()
            .id(patientId)
            .firstName("Jane")
            .lastName("Smith")
            .dateOfBirth(LocalDate.of(1985, 5, 15))
            .gender(Gender.FEMALE)
            .assignedProfessionalId(professionalId)
            .status(PatientStatus.ACTIVE)
            .createdBy(userId)
            .build();
        
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        
        // When
        Patient result = patientService.getById(patientId, userId);
        
        // Then
        assertNotNull(result);
        assertEquals(patientId, result.getId());
        assertEquals("Jane", result.getFirstName());
        verify(patientRepository, times(1)).findById(patientId);
    }
}
