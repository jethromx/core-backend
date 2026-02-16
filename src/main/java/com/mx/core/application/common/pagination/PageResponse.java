package com.mx.core.application.common.pagination;

import java.util.List;

/**
 * Response estándar para endpoints paginados.
 * Incluye datos, información de paginación y metadatos.
 *
 * @param <T> Tipo de dato en el contenido
 */
public record PageResponse<T>(
    List<T> content,
    PageMetadata page
) {
    
    /**
     * Crea un PageResponse vacío
     */
    public static <T> PageResponse<T> empty(int pageNumber, int pageSize) {
        return new PageResponse<>(
            List.of(),
            new PageMetadata(pageNumber, pageSize, 0, 0)
        );
    }
    
    /**
     * Crea un PageResponse desde Spring Data Page
     */
    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return new PageResponse<>(
            page.getContent(),
            new PageMetadata(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
            )
        );
    }
    
    /**
     * Crea un PageResponse manualmente
     */
    public static <T> PageResponse<T> of(List<T> content, int pageNumber, int pageSize, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        return new PageResponse<>(
            content,
            new PageMetadata(pageNumber, pageSize, totalElements, totalPages)
        );
    }
    
    /**
     * Transforma el contenido manteniendo la metadata de paginación
     */
    public <R> PageResponse<R> map(java.util.function.Function<T, R> mapper) {
        List<R> mappedContent = content.stream()
            .map(mapper)
            .toList();
        return new PageResponse<>(mappedContent, page);
    }
}
