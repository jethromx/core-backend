package com.mx.core.application.common.pagination;

/**
 * Metadatos de paginación incluidos en las respuestas.
 */
public record PageMetadata(
    int number,          // Número de página actual (0-based)
    int size,            // Tamaño de página
    long totalElements,  // Total de elementos
    int totalPages,      // Total de páginas
    boolean first,       // Es la primera página
    boolean last,        // Es la última página
    boolean empty        // No tiene contenido
) {
    
    /**
     * Constructor con cálculo automático de flags
     */
    public PageMetadata(int number, int size, long totalElements, int totalPages) {
        this(
            number,
            size,
            totalElements,
            totalPages,
            number == 0,
            number >= totalPages - 1 || totalPages == 0,
            totalElements == 0
        );
    }
}
