package com.mx.core.interfaces.rest.controller;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para solicitudes de exportación personalizada.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportCustomRequest {
    
    /**
     * Nombre base del archivo (sin extensión).
     */
    private String fileName;
    
    /**
     * Lista de headers (columnas) para la exportación.
     */
    private List<String> headers;
    
    /**
     * Lista de datos a exportar.
     * Cada Map representa una fila donde la clave es el header y el valor es el dato.
     */
    private List<Map<String, Object>> data;
}
