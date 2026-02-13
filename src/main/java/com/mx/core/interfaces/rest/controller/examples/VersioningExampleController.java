package com.mx.core.interfaces.rest.controller.examples;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.interfaces.versioning.ApiDeprecated;
import com.mx.core.interfaces.versioning.ApiVersion;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Ejemplo de uso de versionado y deprecación de API.
 * 
 * Este controller muestra:
 * - Cómo versionar endpoints
 * - Cómo marcar endpoints como deprecated
 * - Cómo mantener múltiples versiones simultáneamente
 */
@RestController
@Tag(name = "Versioning Examples", description = "Ejemplos de versionado de API")
public class VersioningExampleController {

    // ============================================
    // VERSIÓN 1 - DEPRECATED
    // ============================================
    
    @ApiVersion(value = "1", since = "1.0.0")
    @ApiDeprecated(
        since = "1.2.0",
        removeIn = "2.0.0",
        replacement = "GET /api/v2/example/{id}",
        reason = "V2 includes additional metadata and improved performance"
    )
    @GetMapping("/api/v1/example/{id}")
    @Operation(
        summary = "Get example by ID (v1 - DEPRECATED)",
        description = "⚠️ This endpoint is deprecated. Use /api/v2/example/{id} instead."
    )
    public ResponseEntity<Map<String, Object>> getExampleV1(@PathVariable String id) {
        return ResponseEntity.ok(Map.of(
            "id", id,
            "data", "Example data v1",
            "version", "1"
        ));
    }
    
    // ============================================
    // VERSIÓN 2 - ACTUAL
    // ============================================
    
    @ApiVersion(value = "2", since = "1.2.0")
    @GetMapping("/api/v2/example/{id}")
    @Operation(
        summary = "Get example by ID (v2 - CURRENT)",
        description = "Current stable version with enhanced data structure"
    )
    public ResponseEntity<Map<String, Object>> getExampleV2(@PathVariable String id) {
        return ResponseEntity.ok(Map.of(
            "id", id,
            "data", "Example data v2",
            "metadata", Map.of(
                "created", "2026-02-13",
                "modified", "2026-02-13"
            ),
            "version", "2"
        ));
    }
    
    // ============================================
    // VERSIÓN 3 - PREVIEW (Beta)
    // ============================================
    
    @ApiVersion(value = "3", since = "1.3.0-beta", preview = true)
    @GetMapping("/api/v3/example/{id}")
    @Operation(
        summary = "Get example by ID (v3 - PREVIEW)",
        description = "⚠️ Preview version - may change without notice. Not for production use."
    )
    public ResponseEntity<Map<String, Object>> getExampleV3(@PathVariable String id) {
        return ResponseEntity.ok(Map.of(
            "id", id,
            "data", "Example data v3",
            "metadata", Map.of(
                "created", "2026-02-13",
                "modified", "2026-02-13",
                "author", "system"
            ),
            "links", Map.of(
                "self", "/api/v3/example/" + id,
                "related", "/api/v3/example/" + id + "/related"
            ),
            "version", "3"
        ));
    }
}
