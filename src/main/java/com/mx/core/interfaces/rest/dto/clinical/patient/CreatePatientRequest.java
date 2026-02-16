package com.mx.core.interfaces.rest.dto.clinical.patient;

import java.time.LocalDate;
import java.util.UUID;

import com.mx.core.domain.valueobject.clinical.Gender;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

/**
 * Request para crear un nuevo paciente.
 * Actor: ASISTENTE o PROFESIONAL
 */
public record CreatePatientRequest(
    @NotBlank(message = "First name is required")
    String firstName,
    
    @NotBlank(message = "Last name is required")
    String lastName,
    
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    LocalDate dateOfBirth,
    
    @NotNull(message = "Gender is required")
    Gender gender,
    
    String phone,
    
    @Email(message = "Invalid email format")
    String email,
    
    AddressDto address,
    
    EmergencyContactDto emergencyContact,
    
    String allergies,
    
    String medicalConditions,
    
    String chiefComplaint,
    
    @NotNull(message = "Assigned professional is required")
    UUID assignedProfessionalId,
    
    String generalNotes
) {}
