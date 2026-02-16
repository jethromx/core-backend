package com.mx.core.interfaces.rest.controller.examples;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.common.filter.FilterCriteria;
import com.mx.core.application.common.filter.FilterOperator;
import com.mx.core.application.common.filter.FilterRequest;
import com.mx.core.application.common.pagination.PageRequest;
import com.mx.core.application.common.pagination.PageResponse;
import com.mx.core.application.common.pagination.PageableFilterRequest;
import com.mx.core.application.common.pagination.SortField;
import com.mx.core.application.common.pagination.SortRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Ejemplos de uso del sistema de paginación y filtrado estandarizado.
 */
@RestController
@RequestMapping("/api/v1/examples/pagination")
@Tag(name = "Pagination Examples", description = "Ejemplos de paginación, sorting y filtrado")
public class PaginationExampleController {

    /**
     * Ejemplo básico de paginación
     */
    @GetMapping("/basic")
    @Operation(summary = "Paginación básica", description = "Ejemplo simple de paginación con valores por defecto")
    public ResponseEntity<PageResponse<Map<String, Object>>> basicPagination(
            @Parameter(description = "Número de página (0-based)") @RequestParam(required = false) Integer page,
            @Parameter(description = "Tamaño de página (1-100)") @RequestParam(required = false) Integer size
    ) {
        PageRequest pageRequest = new PageRequest(page, size);
        
        // Simular datos
        List<Map<String, Object>> allData = generateMockData(100);
        
        // Paginar manualmente (en producción usarías el repositorio)
        int start = pageRequest.page() * pageRequest.size();
        int end = Math.min(start + pageRequest.size(), allData.size());
        List<Map<String, Object>> pageData = allData.subList(start, end);
        
        PageResponse<Map<String, Object>> response = PageResponse.of(
            pageData,
            pageRequest.page(),
            pageRequest.size(),
            allData.size()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Ejemplo con sorting
     */
    @GetMapping("/sorted")
    @Operation(summary = "Paginación con sorting", description = "Ejemplo de paginación con ordenamiento")
    public ResponseEntity<PageResponse<Map<String, Object>>> sortedPagination(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @Parameter(description = "Ordenamiento (ej: name,asc o createdAt,desc)") 
            @RequestParam(required = false) List<String> sort
    ) {
        PageRequest pageRequest = new PageRequest(page, size);
        SortRequest sortRequest = SortRequest.parse(sort);
        
        // Simular datos ordenados
        List<Map<String, Object>> data = generateMockData(50);
        
        // Aplicar ordenamiento (simplificado)
        if (!sortRequest.isEmpty()) {
            data = applySorting(data, sortRequest);
        }
        
        // Paginar
        int start = pageRequest.page() * pageRequest.size();
        int end = Math.min(start + pageRequest.size(), data.size());
        List<Map<String, Object>> pageData = data.subList(start, end);
        
        PageResponse<Map<String, Object>> response = PageResponse.of(
            pageData,
            pageRequest.page(),
            pageRequest.size(),
            data.size()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Ejemplo completo con filtrado
     */
    @GetMapping("/filtered")
    @Operation(summary = "Paginación con filtrado", description = "Ejemplo completo con paginación, sorting y filtrado")
    public ResponseEntity<PageResponse<Map<String, Object>>> filteredPagination(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort,
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) String status,
            @Parameter(description = "Buscar en nombre") @RequestParam(required = false) String search
    ) {
        PageRequest pageRequest = new PageRequest(page, size);
        SortRequest sortRequest = SortRequest.parse(sort);
        
        // Construir filtros
        FilterRequest filterRequest = FilterRequest.empty();
        if (status != null) {
            filterRequest = filterRequest.and("status", FilterOperator.EQUALS, status);
        }
        if (search != null) {
            filterRequest = filterRequest.and("name", FilterOperator.CONTAINS, search);
        }
        
        PageableFilterRequest request = new PageableFilterRequest(pageRequest, sortRequest, filterRequest);
        
        // Simular datos filtrados
        List<Map<String, Object>> data = generateMockData(100);
        
        // Aplicar filtros (simplificado)
        if (!filterRequest.isEmpty()) {
            data = applyFilters(data, filterRequest);
        }
        
        // Aplicar sorting
        if (!sortRequest.isEmpty()) {
            data = applySorting(data, sortRequest);
        }
        
        // Paginar
        int start = pageRequest.page() * pageRequest.size();
        int end = Math.min(start + pageRequest.size(), data.size());
        List<Map<String, Object>> pageData = data.subList(start, end);
        
        PageResponse<Map<String, Object>> response = PageResponse.of(
            pageData,
            pageRequest.page(),
            pageRequest.size(),
            data.size()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Ejemplo usando PageableFilterRequest como objeto
     */
    @PostMapping("/advanced")
    @Operation(summary = "Búsqueda avanzada", description = "Ejemplo con PageableFilterRequest en el body")
    public ResponseEntity<PageResponse<Map<String, Object>>> advancedSearch(
            @RequestBody PageableFilterRequest request
    ) {
        // En producción, pasarías esto directamente al servicio/repositorio
        List<Map<String, Object>> data = generateMockData(100);
        
        // Aplicar filtros
        if (!request.filter().isEmpty()) {
            data = applyFilters(data, request.filter());
        }
        
        // Aplicar sorting
        if (!request.sort().isEmpty()) {
            data = applySorting(data, request.sort());
        }
        
        // Paginar
        int start = request.page().page() * request.page().size();
        int end = Math.min(start + request.page().size(), data.size());
        List<Map<String, Object>> pageData = data.subList(start, end);
        
        PageResponse<Map<String, Object>> response = PageResponse.of(
            pageData,
            request.page().page(),
            request.page().size(),
            data.size()
        );
        
        return ResponseEntity.ok(response);
    }

    // Métodos auxiliares para simulación
    
    private List<Map<String, Object>> generateMockData(int count) {
        return IntStream.range(1, count + 1)
            .mapToObj(i -> {
                Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", i);
                map.put("name", "Item " + i);
                map.put("status", i % 3 == 0 ? "ACTIVE" : i % 3 == 1 ? "INACTIVE" : "PENDING");
                map.put("createdAt", LocalDateTime.now().minusDays(i));
                map.put("value", i * 10);
                return map;
            })
            .toList();
    }
    
    private List<Map<String, Object>> applyFilters(List<Map<String, Object>> data, FilterRequest filter) {
        return data.stream()
            .filter(item -> matchesFilters(item, filter))
            .toList();
    }
    
    private boolean matchesFilters(Map<String, Object> item, FilterRequest filter) {
        return filter.criteria().stream()
            .allMatch(criteria -> matchesCriteria(item, criteria));
    }
    
    private boolean matchesCriteria(Map<String, Object> item, FilterCriteria criteria) {
        Object fieldValue = item.get(criteria.field());
        
        return switch (criteria.operator()) {
            case EQUALS -> fieldValue != null && fieldValue.equals(criteria.value());
            case CONTAINS -> fieldValue != null && 
                fieldValue.toString().toLowerCase().contains(criteria.value().toString().toLowerCase());
            case GREATER_THAN -> fieldValue instanceof Number num && 
                num.doubleValue() > Double.parseDouble(criteria.value().toString());
            default -> true;
        };
    }
    
    private List<Map<String, Object>> applySorting(List<Map<String, Object>> data, SortRequest sort) {
        if (sort.isEmpty()) {
            return data;
        }
        
        SortField firstSort = sort.fields().get(0);
        
        return data.stream()
            .sorted((a, b) -> {
                Comparable<Object> aVal = (Comparable<Object>) a.get(firstSort.field());
                Comparable<Object> bVal = (Comparable<Object>) b.get(firstSort.field());
                
                if (aVal == null && bVal == null) return 0;
                if (aVal == null) return 1;
                if (bVal == null) return -1;
                
                int comparison = aVal.compareTo(bVal);
                return firstSort.direction() == Sort.Direction.DESC ? -comparison : comparison;
            })
            .toList();
    }
}
