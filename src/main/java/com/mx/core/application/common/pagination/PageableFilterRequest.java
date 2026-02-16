package com.mx.core.application.common.pagination;

import com.mx.core.application.common.filter.FilterRequest;

/**
 * Combina paginación, sorting y filtrado en una sola request.
 * Uso: GET /api/v1/users?page=0&size=20&sort=name,asc&status=ACTIVE
 */
public record PageableFilterRequest(
    PageRequest page,
    SortRequest sort,
    FilterRequest filter
) {
    
    /**
     * Constructor con valores por defecto
     */
    public PageableFilterRequest {
        page = page != null ? page : PageRequest.defaults();
        sort = sort != null ? sort : SortRequest.empty();
        filter = filter != null ? filter : FilterRequest.empty();
    }
    
    /**
     * Crea una request con valores por defecto
     */
    public static PageableFilterRequest defaults() {
        return new PageableFilterRequest(
            PageRequest.defaults(),
            SortRequest.empty(),
            FilterRequest.empty()
        );
    }
    
    /**
     * Crea una request solo con paginación
     */
    public static PageableFilterRequest of(PageRequest page) {
        return new PageableFilterRequest(page, null, null);
    }
    
    /**
     * Crea una request con paginación y sorting
     */
    public static PageableFilterRequest of(PageRequest page, SortRequest sort) {
        return new PageableFilterRequest(page, sort, null);
    }
    
    /**
     * Convierte a Spring Data Pageable
     */
    public org.springframework.data.domain.Pageable toPageable() {
        return page.toPageable(sort);
    }
}
