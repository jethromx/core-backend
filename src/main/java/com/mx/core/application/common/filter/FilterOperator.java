package com.mx.core.application.common.filter;

/**
 * Operadores soportados para filtrado.
 */
public enum FilterOperator {
    EQUALS,              // =
    NOT_EQUALS,          // !=
    GREATER_THAN,        // >
    GREATER_THAN_OR_EQUAL, // >=
    LESS_THAN,           // <
    LESS_THAN_OR_EQUAL,  // <=
    CONTAINS,            // LIKE %value%
    STARTS_WITH,         // LIKE value%
    ENDS_WITH,           // LIKE %value
    IN,                  // IN (value1, value2, ...)
    NOT_IN,              // NOT IN (value1, value2, ...)
    IS_NULL,             // IS NULL
    IS_NOT_NULL          // IS NOT NULL
}
