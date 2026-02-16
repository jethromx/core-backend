package com.mx.core.interfaces.rest.controller;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.port.in.ExportDataUseCase;
import com.mx.core.application.port.in.UserUseCase;
import com.mx.core.application.service.i18n.I18nService;
import com.mx.core.domain.model.ExportFormat;
import com.mx.core.domain.model.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controlador REST para exportar datos en diferentes formatos.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/export")
@RequiredArgsConstructor
public class ExportController {
    
    private final ExportDataUseCase exportDataUseCase;
    private final UserUseCase userUseCase;
    private final I18nService i18nService;
    
    /**
     * Exporta la lista de usuarios en el formato especificado.
     * 
     * @param format Formato de exportación (CSV, EXCEL, PDF)
     * @return Archivo con los datos exportados
     */
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('users.read')")
    public ResponseEntity<?> exportUsers(
            @RequestParam(defaultValue = "CSV") ExportFormat format) {
        
        log.info("Exporting users to format: {}", format);
        
        try {
            // Obtener usuarios usando paginación con tamaño grande
            PageRequest pageRequest = new PageRequest(0, 200); // Máximo permitido es 200
            
            var pageResult = userUseCase.search("", pageRequest);
            List<User> users = pageResult.items();
            
            if (users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(i18nService.getMessage("export.no.data").getBytes());
            }
            
            // Preparar datos para exportación
            List<String> headers = Arrays.asList(
                "ID", "Email", "First Name", "Last Name", "Active", "Created At"
            );
            
            List<Map<String, Object>> exportData = users.stream()
                .map(user -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("ID", user.getId());
                    row.put("Email", user.getEmail());
                    row.put("First Name", user.getFirstName());
                    row.put("Last Name", user.getLastName());
                    row.put("Active", user.isActive() ? "Yes" : "No");
                    row.put("Created At", user.getCreatedAt() != null ? 
                        user.getCreatedAt().toString() : "");
                    return row;
                })
                .collect(Collectors.toList());
            
            // Generar nombre de archivo
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("users_%s%s", timestamp, exportDataUseCase.getFileExtension(format));
            
            // Exportar
            ByteArrayOutputStream outputStream = exportDataUseCase.exportData(exportData, headers, format, fileName);
            
            // Preparar respuesta
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.parseMediaType(exportDataUseCase.getContentType(format)));
            responseHeaders.setContentDispositionFormData("attachment", fileName);
            responseHeaders.setContentLength(outputStream.size());
            
            log.info("Successfully exported {} users to {} format", users.size(), format);
            
            return ResponseEntity.ok()
                .headers(responseHeaders)
                .body(outputStream.toByteArray());
                
        } catch (Exception e) {
            log.error("Error exporting users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(i18nService.getMessage("export.failed").getBytes());
        }
    }
    
    /**
     * Endpoint de ejemplo para exportar datos personalizados.
     * 
     * @param format Formato de exportación
     * @return Archivo con los datos exportados
     */
    @PostMapping("/custom")
    @PreAuthorize("hasAuthority('export:custom')")
    public ResponseEntity<?> exportCustomData(
            @RequestParam(defaultValue = "CSV") ExportFormat format,
            @RequestBody ExportCustomRequest request) {
        
        log.info("Exporting custom data to format: {}", format);
        
        try {
            if (request.getData() == null || request.getData().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(i18nService.getMessage("export.no.data").getBytes());
            }
            
            if (request.getHeaders() == null || request.getHeaders().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(i18nService.getMessage("export.no.headers").getBytes());
            }
            
            // Generar nombre de archivo
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String baseFileName = request.getFileName() != null ? request.getFileName() : "export";
            String fileName = String.format("%s_%s%s", baseFileName, timestamp, 
                exportDataUseCase.getFileExtension(format));
            
            // Exportar
            ByteArrayOutputStream outputStream = exportDataUseCase.exportData(
                request.getData(), 
                request.getHeaders(), 
                format, 
                fileName
            );
            
            // Preparar respuesta
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.parseMediaType(exportDataUseCase.getContentType(format)));
            responseHeaders.setContentDispositionFormData("attachment", fileName);
            responseHeaders.setContentLength(outputStream.size());
            
            log.info("Successfully exported {} rows to {} format", request.getData().size(), format);
            
            return ResponseEntity.ok()
                .headers(responseHeaders)
                .body(outputStream.toByteArray());
                
        } catch (Exception e) {
            log.error("Error exporting custom data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(i18nService.getMessage("export.failed").getBytes());
        }
    }
}
