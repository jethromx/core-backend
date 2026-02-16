package com.mx.core.domain.valueobject.clinical;

/**
 * Contacto de emergencia del paciente.
 * Value object inmutable que representa la información de contacto de emergencia.
 */
public record EmergencyContact(
    String name,
    String phone,
    String relationship
) {
    public EmergencyContact {
        // Validaciones
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("Emergency contact name cannot be blank");
        }
        if (name != null && name.length() > 200) {
            throw new IllegalArgumentException("Emergency contact name is too long (max 200 characters)");
        }
        if (phone != null && phone.length() > 20) {
            throw new IllegalArgumentException("Emergency contact phone is too long (max 20 characters)");
        }
        if (relationship != null && relationship.length() > 100) {
            throw new IllegalArgumentException("Relationship description is too long (max 100 characters)");
        }
    }
    
    /**
     * Crea un contacto de emergencia vacío.
     */
    public static EmergencyContact empty() {
        return new EmergencyContact(null, null, null);
    }
    
    /**
     * Verifica si el contacto de emergencia está vacío (todos los campos null).
     */
    public boolean isEmpty() {
        return name == null && phone == null && relationship == null;
    }
    
    /**
     * Verifica si el contacto de emergencia está completo (tiene nombre y teléfono).
     */
    public boolean isComplete() {
        return name != null && !name.isBlank() && phone != null && !phone.isBlank();
    }
}
