package com.mx.core.interfaces.versioning;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para marcar endpoints como deprecated con información detallada.
 * <p>
 * Ejemplo de uso:
 * <pre>
 * {@code
 * @ApiDeprecated(
 *     since = "1.2.0",
 *     removeIn = "2.0.0",
 *     replacement = "GET /api/v2/users"
 * )
 * @GetMapping("/users")
 * public ResponseEntity<?> getUsers() { ... }
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiDeprecated {
    
    /**
     * Versión desde la cual se deprecó
     */
    String since();
    
    /**
     * Versión en la cual se eliminará
     */
    String removeIn();
    
    /**
     * Endpoint o funcionalidad que reemplaza a este
     */
    String replacement() default "";
    
    /**
     * Razón de la deprecación
     */
    String reason() default "This endpoint is deprecated and will be removed in a future version";
    
    /**
     * URL de documentación sobre la migración
     */
    String documentationUrl() default "";
}
