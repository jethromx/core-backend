package com.mx.core.interfaces.rest.dto.clinical.patient;

/**
 * DTO para contacto de emergencia.
 */
public record EmergencyContactDto(
    String name,
    String phone,
    String relationship
) {}
