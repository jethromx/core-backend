package com.mx.core.application.port.in;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import com.mx.core.domain.model.ExportFormat;

/**
 * Puerto de entrada para exportación de datos.
 * Define el caso de uso de exportación.
 */
public interface ExportDataUseCase {
    
    /**
     * Exporta datos a un formato específico.
     *
     * @param data Datos a exportar (lista de mapas)
     * @param headers Headers de las columnas
     * @param format Formato de exportación (CSV, EXCEL, PDF)
     * @param fileName Nombre del archivo (sin extensión)
     * @return Contenido del archivo exportado
     */
    ByteArrayOutputStream exportData(
        List<Map<String, Object>> data,
        List<String> headers,
        ExportFormat format,
        String fileName
    );
    
    /**
     * Obtiene el content-type para un formato de exportación.
     *
     * @param format Formato de exportación
     * @return Content-type MIME
     */
    String getContentType(ExportFormat format);
    
    /**
     * Obtiene la extensión de archivo para un formato.
     *
     * @param format Formato de exportación
     * @return Extensión de archivo (ej: ".csv", ".xlsx", ".pdf")
     */
    String getFileExtension(ExportFormat format);
}
