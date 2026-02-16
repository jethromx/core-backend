package com.mx.core.application.common.pagination;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;

/**
 * DTO para parámetros de ordenamiento en requests.
 * Uso: GET /api/v1/users?sort=name,asc&sort=createdAt,desc
 */
public record SortRequest(
    List<SortField> fields
) {
    
    /**
     * Constructor que acepta campos individuales
     */
    public SortRequest {
        fields = fields != null ? fields : new ArrayList<>();
    }
    
    /**
     * Crea un SortRequest vacío
     */
    public static SortRequest empty() {
        return new SortRequest(List.of());
    }
    
    /**
     * Crea un SortRequest con un solo campo
     */
    public static SortRequest of(String field, Sort.Direction direction) {
        return new SortRequest(List.of(new SortField(field, direction)));
    }
    
    /**
     * Crea un SortRequest con múltiples campos
     */
    public static SortRequest of(List<SortField> fields) {
        return new SortRequest(fields);
    }
    
    /**
     * Parsea strings como "name,asc" o "createdAt,desc"
     */
    public static SortRequest parse(List<String> sortParams) {
        if (sortParams == null || sortParams.isEmpty()) {
            return empty();
        }
        
        List<SortField> fields = sortParams.stream()
            .map(SortField::parse)
            .toList();
        
        return new SortRequest(fields);
    }
    
    /**
     * Verifica si hay campos de ordenamiento
     */
    public boolean isEmpty() {
        return fields == null || fields.isEmpty();
    }
    
    /**
     * Convierte a Spring Data Sort
     */
    public Sort toSort() {
        if (isEmpty()) {
            return Sort.unsorted();
        }
        
        List<Sort.Order> orders = fields.stream()
            .map(f -> new Sort.Order(f.direction(), f.field()))
            .toList();
        
        return Sort.by(orders);
    }
}
