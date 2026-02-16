package com.mx.core.interfaces.rest.dto.clinical.patient;

/**
 * DTO para dirección.
 */
public record AddressDto(
    String street,
    String city,
    String state,
    String postalCode,
    String country
) {}
