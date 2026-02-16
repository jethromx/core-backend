package com.mx.core.application.common.filter;

import java.util.ArrayList;
import java.util.List;

/**
 * Request genérico para filtrado de datos.
 * Soporta múltiples criterios de filtrado con operadores.
 */
public record FilterRequest(
    List<FilterCriteria> criteria
) {
    
    /**
     * Constructor con validación
     */
    public FilterRequest {
        criteria = criteria != null ? criteria : new ArrayList<>();
    }
    
    /**
     * Crea un FilterRequest vacío
     */
    public static FilterRequest empty() {
        return new FilterRequest(List.of());
    }
    
    /**
     * Crea un FilterRequest con un solo criterio
     */
    public static FilterRequest of(String field, FilterOperator operator, Object value) {
        return new FilterRequest(List.of(new FilterCriteria(field, operator, value)));
    }
    
    /**
     * Crea un FilterRequest con múltiples criterios
     */
    public static FilterRequest of(List<FilterCriteria> criteria) {
        return new FilterRequest(criteria);
    }
    
    /**
     * Verifica si hay criterios de filtrado
     */
    public boolean isEmpty() {
        return criteria == null || criteria.isEmpty();
    }
    
    /**
     * Agrega un nuevo criterio
     */
    public FilterRequest and(String field, FilterOperator operator, Object value) {
        List<FilterCriteria> newCriteria = new ArrayList<>(criteria);
        newCriteria.add(new FilterCriteria(field, operator, value));
        return new FilterRequest(newCriteria);
    }
}
