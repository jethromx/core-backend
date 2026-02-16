package com.mx.core.application.common.filter;

/**
 * Criterio individual de filtrado.
 */
public record FilterCriteria(
    String field,           // Campo a filtrar (ej: "email", "status")
    FilterOperator operator, // Operador de comparación
    Object value            // Valor a comparar
) {
    
    /**
     * Constructor con validación
     */
    public FilterCriteria {
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("Filter field cannot be null or empty");
        }
        if (operator == null) {
            throw new IllegalArgumentException("Filter operator cannot be null");
        }
    }
    
    /**
     * Crea un criterio de igualdad
     */
    public static FilterCriteria equals(String field, Object value) {
        return new FilterCriteria(field, FilterOperator.EQUALS, value);
    }
    
    /**
     * Crea un criterio de contiene (LIKE %value%)
     */
    public static FilterCriteria contains(String field, String value) {
        return new FilterCriteria(field, FilterOperator.CONTAINS, value);
    }
    
    /**
     * Crea un criterio de mayor que
     */
    public static FilterCriteria greaterThan(String field, Object value) {
        return new FilterCriteria(field, FilterOperator.GREATER_THAN, value);
    }
    
    /**
     * Crea un criterio de menor que
     */
    public static FilterCriteria lessThan(String field, Object value) {
        return new FilterCriteria(field, FilterOperator.LESS_THAN, value);
    }
    
    /**
     * Crea un criterio IN (valor en lista)
     */
    public static FilterCriteria in(String field, Object... values) {
        return new FilterCriteria(field, FilterOperator.IN, values);
    }
}
