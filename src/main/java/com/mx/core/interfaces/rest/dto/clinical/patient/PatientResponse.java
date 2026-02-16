package com.mx.core.interfaces.rest.dto.clinical.patient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.mx.core.domain.valueobject.clinical.Gender;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

/**
 * Response con información completa del paciente.
 */
public record PatientResponse(
    UUID id,
    String firstName,
    String lastName,
    String fullName,
    LocalDate dateOfBirth,
    int age,
    Gender gender,
    String phone,
    String email,
    AddressDto address,
    EmergencyContactDto emergencyContact,
    String allergies,
    String medicalConditions,
    String chiefComplaint,
    UUID assignedProfessionalId,
    PatientStatus status,
    String generalNotes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
