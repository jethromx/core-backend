package com.mx.core.interfaces.versioning;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller que expone información sobre las versiones del API disponibles.
 */
@RestController
@RequestMapping("/api/versions")
@Tag(name = "API Versions", description = "Información sobre versiones del API")
public class ApiVersionController {

    @GetMapping
    @Operation(summary = "Listar todas las versiones del API")
    public ResponseEntity<List<ApiVersionInfo>> listVersions() {
        List<ApiVersionInfo> versions = List.of(
            new ApiVersionInfo(
                "v1",
                "current",
                LocalDate.of(2026, 2, 1),
                null,
                null,
                "Primera versión estable del API"
            )
        );
        
        return ResponseEntity.ok(versions);
    }
    
    @GetMapping("/current")
    @Operation(summary = "Obtener la versión actual del API")
    public ResponseEntity<Map<String, Object>> currentVersion() {
        return ResponseEntity.ok(Map.of(
            "version", "v1",
            "status", "current",
            "baseUrl", "/api/v1"
        ));
    }
    
    @GetMapping("/policy")
    @Operation(summary = "Obtener la política de versionado y deprecación")
    public ResponseEntity<Map<String, Object>> deprecationPolicy() {
        return ResponseEntity.ok(Map.of(
            "versioningStrategy", "URL-based versioning (/api/v{version}/...)",
            "deprecationNotice", "6 months minimum before removal",
            "sunsetHeader", "Deprecation header will be sent with deprecated endpoints",
            "supportWindow", "Each major version supported for at least 12 months",
            "documentation", "/docs/API_VERSIONING.md"
        ));
    }
}
