package com.mx.core.interfaces.versioning;

import java.time.LocalDate;

/**
 * Información sobre una versión del API.
 * Usado para documentación y gestión del ciclo de vida.
 */
public record ApiVersionInfo(
    String version,
    String status, // "current", "deprecated", "sunset"
    LocalDate releaseDate,
    LocalDate deprecationDate,
    LocalDate sunsetDate,
    String notes
) {
    
    public boolean isDeprecated() {
        return "deprecated".equals(status) || "sunset".equals(status);
    }
    
    public boolean isSunset() {
        return "sunset".equals(status);
    }
    
    public boolean isCurrent() {
        return "current".equals(status);
    }
}
