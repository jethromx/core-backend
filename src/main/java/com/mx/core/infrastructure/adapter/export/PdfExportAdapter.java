package com.mx.core.infrastructure.adapter.export;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.mx.core.application.port.out.DataExportPort;
import com.mx.core.domain.model.ExportFormat;

import lombok.extern.slf4j.Slf4j;

/**
 * Adaptador para exportar datos a formato PDF.
 */
@Slf4j
@Component
public class PdfExportAdapter implements DataExportPort {
    
    @Override
    public ByteArrayOutputStream export(List<Map<String, Object>> data, List<String> headers, ExportFormat format) {
        log.debug("Exporting {} rows to PDF", data.size());
        
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdf);
            
            // Crear tabla
            float[] columnWidths = new float[headers.size()];
            for (int i = 0; i < headers.size(); i++) {
                columnWidths[i] = 1f;
            }
            
            com.itextpdf.layout.element.Table table = new com.itextpdf.layout.element.Table(UnitValue.createPercentArray(columnWidths));
            table.useAllAvailableWidth();
            
            // Headers
            for (String header : headers) {
                Cell cell = new Cell()
                    .add(new Paragraph(header).setBold())
                    .setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.CENTER);
                table.addCell(cell);
            }
            
            // Datos
            for (Map<String, Object> row : data) {
                for (String header : headers) {
                    Object value = row.get(header);
                    String cellValue = value != null ? value.toString() : "";
                    table.addCell(new Cell().add(new Paragraph(cellValue)));
                }
            }
            
            document.add(table);
            document.close();
            
            return baos;
            
        } catch (Exception e) {
            log.error("Error exporting to PDF", e);
            throw new RuntimeException("Failed to export to PDF", e);
        }
    }
    
    @Override
    public boolean supports(ExportFormat format) {
        return format == ExportFormat.PDF;
    }
}
