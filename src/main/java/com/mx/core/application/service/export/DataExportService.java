package com.mx.core.application.service.export;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.mx.core.application.port.in.ExportDataUseCase;
import com.mx.core.application.port.out.DataExportPort;
import com.mx.core.domain.model.ExportFormat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio de exportación de datos.
 * Coordina la exportación a diferentes formatos (CSV, Excel, PDF).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataExportService implements ExportDataUseCase {
    
    private final List<DataExportPort> exporters;
    
    @Override
    public ByteArrayOutputStream exportData(
        List<Map<String, Object>> data,
        List<String> headers,
        ExportFormat format,
        String fileName
    ) {
        log.info("Exporting data to format: {} (file: {})", format, fileName);
        
        if (data == null || data.isEmpty()) {
            log.warn("No data to export");
            throw new IllegalArgumentException("No data to export");
        }
        
        DataExportPort exporter = exporters.stream()
            .filter(exp -> exp.supports(format))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unsupported format: " + format));
        
        ByteArrayOutputStream output = exporter.export(data, headers, format);
        log.info("Export completed successfully. Size: {} bytes", output.size());
        
        return output;
    }
    
    @Override
    public String getContentType(ExportFormat format) {
        return switch (format) {
            case CSV -> "text/csv";
            case EXCEL -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case PDF -> "application/pdf";
        };
    }
    
    @Override
    public String getFileExtension(ExportFormat format) {
        return switch (format) {
            case CSV -> ".csv";
            case EXCEL -> ".xlsx";
            case PDF -> ".pdf";
        };
    }
}
