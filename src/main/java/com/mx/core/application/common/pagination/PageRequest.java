package com.mx.core.application.common.pagination;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * DTO para parámetros de paginación en requests.
 * Uso: GET /api/v1/users?page=0&size=20
 */
public record PageRequest(
    @Min(0) Integer page,
    @Min(1) @Max(100) Integer size
) {
    
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;
    
    /**
     * Constructor con valores por defecto
     */
    public PageRequest {
        page = page != null ? page : DEFAULT_PAGE;
        size = size != null ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;
    }
    
    /**
     * Crea un PageRequest con valores por defecto
     */
    public static PageRequest defaults() {
        return new PageRequest(DEFAULT_PAGE, DEFAULT_SIZE);
    }
    
    /**
     * Convierte a Spring Data Pageable
     */
    public org.springframework.data.domain.Pageable toPageable() {
        return org.springframework.data.domain.PageRequest.of(page, size);
    }
    
    /**
     * Convierte a Spring Data Pageable con sorting
     */
    public org.springframework.data.domain.Pageable toPageable(SortRequest sort) {
        if (sort == null || sort.isEmpty()) {
            return toPageable();
        }
        return org.springframework.data.domain.PageRequest.of(page, size, sort.toSort());
    }
}
