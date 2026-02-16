package com.mx.core.application.port.out;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import com.mx.core.domain.model.ExportFormat;

/**
 * Puerto de salida para exportación de datos.
 * Define las operaciones que debe implementar un exportador.
 */
public interface DataExportPort {
    
    /**
     * Exporta datos a un formato específico.
     *
     * @param data Lista de mapas representando filas de datos
     * @param headers Headers de las columnas
     * @param format Formato de exportación
     * @return ByteArrayOutputStream con los datos exportados
     */
    ByteArrayOutputStream export(List<Map<String, Object>> data, List<String> headers, ExportFormat format);
    
    /**
     * Verifica si el formato es soportado por este exportador.
     *
     * @param format Formato a verificar
     * @return true si es soportado
     */
    boolean supports(ExportFormat format);
}
