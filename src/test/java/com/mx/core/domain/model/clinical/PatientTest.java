package com.mx.core.domain.model.clinical;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.domain.valueobject.clinical.Gender;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

class PatientTest {
    
    @Test
    void shouldCreateValidPatient() {
        // Given
        UUID id = UUID.randomUUID();
        String firstName = "John";
        String lastName = "Doe";
        LocalDate dateOfBirth = LocalDate.of(1990, 1, 1);
        Gender gender = Gender.MALE;
        UUID professionalId = UUID.randomUUID();
        UUID createdByUserId = UUID.randomUUID();
        
        // When
        Patient patient = Patient.builder()
            .id(id)
            .firstName(firstName)
            .lastName(lastName)
            .dateOfBirth(dateOfBirth)
            .gender(gender)
            .assignedProfessionalId(professionalId)
            .status(PatientStatus.ACTIVE)
            .createdBy(createdByUserId)
            .build();
        
        // Then
        assertNotNull(patient);
        assertEquals(id, patient.getId());
        assertEquals(firstName, patient.getFirstName());
        assertEquals(lastName, patient.getLastName());
        assertEquals("John Doe", patient.getFullName());
        assertEquals(dateOfBirth, patient.getDateOfBirth());
        assertTrue(patient.isActive());
    }
    
    @Test
    void shouldCalculateAgeCorrectly() {
        // Given
        LocalDate birthDate = LocalDate.now().minusYears(30);
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Jane")
            .lastName("Smith")
            .dateOfBirth(birthDate)
            .gender(Gender.FEMALE)
            .assignedProfessionalId(UUID.randomUUID())
            .status(PatientStatus.ACTIVE)
            .createdBy(UUID.randomUUID())
            .build();
        
        // When
        int age = patient.getAge();
        
        // Then
        assertEquals(30, age);
    }
    
    @Test
    void shouldDeactivatePatient() {
        // Given
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Test")
            .lastName("Patient")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.OTHER)
            .assignedProfessionalId(UUID.randomUUID())
            .status(PatientStatus.ACTIVE)
            .createdBy(UUID.randomUUID())
            .build();
        
        // When
        patient.deactivate();
        
        // Then
        assertFalse(patient.isActive());
        assertEquals(PatientStatus.INACTIVE, patient.getStatus());
    }
    
    @Test
    void shouldReassignToNewProfessional() {
        // Given
        UUID oldProfessional = UUID.randomUUID();
        UUID newProfessional = UUID.randomUUID();
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Test")
            .lastName("Patient")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.FEMALE)
            .assignedProfessionalId(oldProfessional)
            .status(PatientStatus.ACTIVE)
            .createdBy(UUID.randomUUID())
            .build();
        
        // When
        patient.reassignToProfessional(newProfessional);
        
        // Then
        assertTrue(patient.isAssignedTo(newProfessional));
        assertFalse(patient.isAssignedTo(oldProfessional));
    }
    
    @Test
    void shouldUpdateContactInformation() {
        // Given
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Test")
            .lastName("Patient")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.MALE)
            .assignedProfessionalId(UUID.randomUUID())
            .status(PatientStatus.ACTIVE)
            .createdBy(UUID.randomUUID())
            .build();
        
        Address newAddress = new Address(
            "123 Main St", "New York", "NY", "10001", "USA"
        );
        EmergencyContact newContact = new EmergencyContact(
            "Jane Doe", "555-1234", "Spouse"
        );
        
        // When
        patient.updateContactInfo("555-9999", "test@example.com", newAddress);
        patient.updateEmergencyContact(newContact);
        
        // Then
        assertEquals("555-9999", patient.getPhone());
        assertEquals("test@example.com", patient.getEmail());
        assertEquals(newAddress, patient.getAddress());
        assertEquals(newContact, patient.getEmergencyContact());
    }
    
    @Test
    void shouldReturnTrueForCompleteEmergencyContact() {
        // Given
        EmergencyContact complete = new EmergencyContact("John", "555-1234", "Brother");
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Test")
            .lastName("Patient")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.MALE)
            .assignedProfessionalId(UUID.randomUUID())
            .status(PatientStatus.ACTIVE)
            .emergencyContact(complete)
            .createdBy(UUID.randomUUID())
            .build();
        
        // When/Then
        assertTrue(complete.isComplete());
    }
    
    @Test
    void shouldReturnFalseForIncompleteEmergencyContact() {
        // Given
        EmergencyContact incomplete = new EmergencyContact("John", null, "Brother");
        Patient patient = Patient.builder()
            .id(UUID.randomUUID())
            .firstName("Test")
            .lastName("Patient")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .gender(Gender.MALE)
            .assignedProfessionalId(UUID.randomUUID())
            .status(PatientStatus.ACTIVE)
            .emergencyContact(incomplete)
            .createdBy(UUID.randomUUID())
            .build();
        
        // When/Then
        assertFalse(incomplete.isComplete());
    }
}
