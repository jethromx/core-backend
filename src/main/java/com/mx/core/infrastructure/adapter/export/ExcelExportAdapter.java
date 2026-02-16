package com.mx.core.infrastructure.adapter.export;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.DataExportPort;
import com.mx.core.domain.model.ExportFormat;

import lombok.extern.slf4j.Slf4j;

/**
 * Adaptador para exportar datos a formato Excel (XLSX).
 */
@Slf4j
@Component
public class ExcelExportAdapter implements DataExportPort {
    
    @Override
    public ByteArrayOutputStream export(List<Map<String, Object>> data, List<String> headers, ExportFormat format) {
        log.debug("Exporting {} rows to Excel", data.size());
        
        try (org.apache.poi.ss.usermodel.Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Data");
            
            // Crear estilo para headers
            org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            
            // Escribir headers
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            // Escribir datos
            int rowNum = 1;
            for (Map<String, Object> rowData : data) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < headers.size(); i++) {
                    org.apache.poi.ss.usermodel.Cell cell = row.createCell(i);
                    Object value = rowData.get(headers.get(i));
                    
                    if (value != null) {
                        if (value instanceof Number) {
                            cell.setCellValue(((Number) value).doubleValue());
                        } else if (value instanceof Boolean) {
                            cell.setCellValue((Boolean) value);
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(baos);
            return baos;
            
        } catch (Exception e) {
            log.error("Error exporting to Excel", e);
            throw new RuntimeException("Failed to export to Excel", e);
        }
    }
    
    @Override
    public boolean supports(ExportFormat format) {
        return format == ExportFormat.EXCEL;
    }
}
