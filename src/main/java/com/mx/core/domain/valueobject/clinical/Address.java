package com.mx.core.domain.valueobject.clinical;

/**
 * Dirección del paciente.
 * Value object inmutable que representa una dirección física.
 */
public record Address(
    String street,
    String city,
    String state,
    String postalCode,
    String country
) {
    public Address {
        // Validaciones básicas
        if (street != null && street.length() > 200) {
            throw new IllegalArgumentException("Street address is too long (max 200 characters)");
        }
        if (city != null && city.length() > 100) {
            throw new IllegalArgumentException("City name is too long (max 100 characters)");
        }
        if (state != null && state.length() > 100) {
            throw new IllegalArgumentException("State name is too long (max 100 characters)");
        }
        if (postalCode != null && postalCode.length() > 20) {
            throw new IllegalArgumentException("Postal code is too long (max 20 characters)");
        }
        if (country != null && country.length() > 100) {
            throw new IllegalArgumentException("Country name is too long (max 100 characters)");
        }
    }
    
    /**
     * Crea una dirección vacía.
     */
    public static Address empty() {
        return new Address(null, null, null, null, null);
    }
    
    /**
     * Verifica si la dirección está vacía (todos los campos null).
     */
    public boolean isEmpty() {
        return street == null && city == null && state == null && 
               postalCode == null && country == null;
    }
    
    /**
     * Retorna una representación de texto completa de la dirección.
     */
    public String toFullString() {
        StringBuilder sb = new StringBuilder();
        if (street != null) sb.append(street);
        if (city != null) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(city);
        }
        if (state != null) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(state);
        }
        if (postalCode != null) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(postalCode);
        }
        if (country != null) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(country);
        }
        return sb.toString();
    }
}
