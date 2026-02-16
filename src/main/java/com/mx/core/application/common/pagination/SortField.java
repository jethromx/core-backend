package com.mx.core.application.common.pagination;

import org.springframework.data.domain.Sort;

/**
 * Representa un campo de ordenamiento con su dirección.
 */
public record SortField(
    String field,
    Sort.Direction direction
) {
    
    /**
     * Constructor con validación
     */
    public SortField {
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("Sort field cannot be null or empty");
        }
        direction = direction != null ? direction : Sort.Direction.ASC;
    }
    
    /**
     * Crea un campo ascendente
     */
    public static SortField asc(String field) {
        return new SortField(field, Sort.Direction.ASC);
    }
    
    /**
     * Crea un campo descendente
     */
    public static SortField desc(String field) {
        return new SortField(field, Sort.Direction.DESC);
    }
    
    /**
     * Parsea un string como "field,direction"
     * Ejemplos: "name,asc", "createdAt,desc", "email"
     */
    public static SortField parse(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            throw new IllegalArgumentException("Sort parameter cannot be null or empty");
        }
        
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        
        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1) {
            String directionStr = parts[1].trim().toUpperCase();
            direction = Sort.Direction.fromString(directionStr);
        }
        
        return new SortField(field, direction);
    }
}
