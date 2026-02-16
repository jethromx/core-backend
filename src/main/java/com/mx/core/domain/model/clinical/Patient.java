package com.mx.core.domain.model.clinical;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.UUID;

import com.mx.core.domain.valueobject.clinical.Address;
import com.mx.core.domain.valueobject.clinical.EmergencyContact;
import com.mx.core.domain.valueobject.clinical.Gender;
import com.mx.core.domain.valueobject.clinical.PatientStatus;

/**
 * Paciente - Agregado raíz del dominio Clinical CRM.
 * 
 * Representa a un paciente del consultorio con su información personal,
 * de contacto, emergencia y asignación a un profesional de salud.
 * 
 * Alta de paciente:
 * - Captura datos básicos (nombre, teléfono, email, fecha nacimiento)
 * - Datos opcionales: alergias, condiciones médicas, motivo de consulta
 * - Se asigna a un profesional
 * - Se genera expediente automáticamente
 */
public class Patient {
    
    // Identificación
    private UUID id;
    
    // Datos personales básicos
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private Gender gender;
    
    // Contacto
    private String phone;
    private String email;
    private Address address;
    private EmergencyContact emergencyContact;
    
    // Datos clínicos opcionales (para el alta)
    private String allergies;
    private String medicalConditions;
    private String chiefComplaint; // Motivo de consulta inicial
    
    // Asignación y estado
    private UUID assignedProfessionalId;
    private PatientStatus status;
    
    // Notas generales (NO clínicas - visible para asistentes)
    private String generalNotes;
    
    // Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
    
    // Constructor privado - usar Builder
    private Patient(Builder builder) {
        this.id = builder.id;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.dateOfBirth = builder.dateOfBirth;
        this.gender = builder.gender;
        this.phone = builder.phone;
        this.email = builder.email;
        this.address = builder.address != null ? builder.address : Address.empty();
        this.emergencyContact = builder.emergencyContact != null ? builder.emergencyContact : EmergencyContact.empty();
        this.allergies = builder.allergies;
        this.medicalConditions = builder.medicalConditions;
        this.chiefComplaint = builder.chiefComplaint;
        this.assignedProfessionalId = builder.assignedProfessionalId;
        this.status = builder.status != null ? builder.status : PatientStatus.ACTIVE;
        this.generalNotes = builder.generalNotes;
        this.createdAt = builder.createdAt != null ? builder.createdAt : LocalDateTime.now();
        this.updatedAt = builder.updatedAt != null ? builder.updatedAt : LocalDateTime.now();
        this.createdBy = builder.createdBy;
        
        validate();
    }
    
    private void validate() {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (firstName.length() > 100) {
            throw new IllegalArgumentException("First name is too long (max 100 characters)");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (lastName.length() > 100) {
            throw new IllegalArgumentException("Last name is too long (max 100 characters)");
        }
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Gender is required");
        }
        if (assignedProfessionalId == null) {
            throw new IllegalArgumentException("Assigned professional is required");
        }
        if (createdBy == null) {
            throw new IllegalArgumentException("Created by user is required");
        }
    }
    
    // ============================================
    // MÉTODOS DE NEGOCIO
    // ============================================
    
    /**
     * Desactiva el paciente en el sistema.
     * Un paciente inactivo no puede agendar nuevas citas.
     */
    public void deactivate() {
        this.status = PatientStatus.INACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Reactiva el paciente en el sistema.
     */
    public void reactivate() {
        this.status = PatientStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Actualiza la información de contacto del paciente.
     */
    public void updateContactInfo(String phone, String email, Address address) {
        this.phone = phone;
        this.email = email;
        this.address = address != null ? address : Address.empty();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Actualiza el contacto de emergencia.
     */
    public void updateEmergencyContact(EmergencyContact emergencyContact) {
        this.emergencyContact = emergencyContact != null ? emergencyContact : EmergencyContact.empty();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Reasigna el paciente a otro profesional.
     */
    public void reassignToProfessional(UUID newProfessionalId) {
        if (newProfessionalId == null) {
            throw new IllegalArgumentException("New professional ID cannot be null");
        }
        this.assignedProfessionalId = newProfessionalId;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Actualiza las notas generales (no clínicas).
     */
    public void updateGeneralNotes(String notes) {
        this.generalNotes = notes;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Actualiza información clínica básica (alergias, condiciones).
     */
    public void updateMedicalInfo(String allergies, String medicalConditions) {
        this.allergies = allergies;
        this.medicalConditions = medicalConditions;
        this.updatedAt = LocalDateTime.now();
    }
    
    // ============================================
    // MÉTODOS DE CONSULTA
    // ============================================
    
    /**
     * Retorna el nombre completo del paciente.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Calcula la edad actual del paciente.
     */
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    
    /**
     * Verifica si el paciente está activo.
     */
    public boolean isActive() {
        return status == PatientStatus.ACTIVE;
    }
    
    /**
     * Verifica si el paciente está inactivo.
     */
    public boolean isInactive() {
        return status == PatientStatus.INACTIVE;
    }
    
    /**
     * Verifica si el paciente está asignado a un profesional específico.
     */
    public boolean isAssignedTo(UUID professionalId) {
        return this.assignedProfessionalId.equals(professionalId);
    }
    
    // ============================================
    // GETTERS
    // ============================================
    
    public UUID getId() {
        return id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public Address getAddress() {
        return address;
    }
    
    public EmergencyContact getEmergencyContact() {
        return emergencyContact;
    }
    
    public String getAllergies() {
        return allergies;
    }
    
    public String getMedicalConditions() {
        return medicalConditions;
    }
    
    public String getChiefComplaint() {
        return chiefComplaint;
    }
    
    public UUID getAssignedProfessionalId() {
        return assignedProfessionalId;
    }
    
    public PatientStatus getStatus() {
        return status;
    }
    
    public String getGeneralNotes() {
        return generalNotes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    // ============================================
    // BUILDER PATTERN
    // ============================================
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private UUID id;
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        private Gender gender;
        private String phone;
        private String email;
        private Address address;
        private EmergencyContact emergencyContact;
        private String allergies;
        private String medicalConditions;
        private String chiefComplaint;
        private UUID assignedProfessionalId;
        private PatientStatus status;
        private String generalNotes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private UUID createdBy;
        
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }
        
        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        
        public Builder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }
        
        public Builder gender(Gender gender) {
            this.gender = gender;
            return this;
        }
        
        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }
        
        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder address(Address address) {
            this.address = address;
            return this;
        }
        
        public Builder emergencyContact(EmergencyContact emergencyContact) {
            this.emergencyContact = emergencyContact;
            return this;
        }
        
        public Builder allergies(String allergies) {
            this.allergies = allergies;
            return this;
        }
        
        public Builder medicalConditions(String medicalConditions) {
            this.medicalConditions = medicalConditions;
            return this;
        }
        
        public Builder chiefComplaint(String chiefComplaint) {
            this.chiefComplaint = chiefComplaint;
            return this;
        }
        
        public Builder assignedProfessionalId(UUID assignedProfessionalId) {
            this.assignedProfessionalId = assignedProfessionalId;
            return this;
        }
        
        public Builder status(PatientStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder generalNotes(String generalNotes) {
            this.generalNotes = generalNotes;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }
        
        public Builder createdBy(UUID createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        
        public Patient build() {
            return new Patient(this);
        }
    }
}
