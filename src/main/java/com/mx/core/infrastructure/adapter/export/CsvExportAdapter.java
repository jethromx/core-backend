package com.mx.core.infrastructure.adapter.export;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.DataExportPort;
import com.mx.core.domain.model.ExportFormat;
import com.opencsv.CSVWriter;

import lombok.extern.slf4j.Slf4j;

/**
 * Adaptador para exportar datos a formato CSV.
 */
@Slf4j
@Component
public class CsvExportAdapter implements DataExportPort {
    
    @Override
    public ByteArrayOutputStream export(List<Map<String, Object>> data, List<String> headers, ExportFormat format) {
        log.debug("Exporting {} rows to CSV", data.size());
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter osw = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
             CSVWriter writer = new CSVWriter(osw)) {
            
            // Escribir headers
            String[] headerArray = headers.toArray(new String[0]);
            writer.writeNext(headerArray);
            
            // Escribir datos
            for (Map<String, Object> row : data) {
                String[] rowData = headers.stream()
                    .map(header -> {
                        Object value = row.get(header);
                        return value != null ? value.toString() : "";
                    })
                    .toArray(String[]::new);
                writer.writeNext(rowData);
            }
            
            writer.flush();
            return baos;
            
        } catch (Exception e) {
            log.error("Error exporting to CSV", e);
            throw new RuntimeException("Failed to export to CSV", e);
        }
    }
    
    @Override
    public boolean supports(ExportFormat format) {
        return format == ExportFormat.CSV;
    }
}
