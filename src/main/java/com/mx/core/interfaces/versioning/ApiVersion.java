package com.mx.core.interfaces.versioning;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para indicar la versión de un endpoint de API.
 * <p>
 * Ejemplo de uso:
 * <pre>
 * {@code
 * @ApiVersion(value = "1", since = "1.0.0")
 * @GetMapping("/users")
 * public ResponseEntity<List<UserDTO>> getUsers() { ... }
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiVersion {
    
    /**
     * Versión del API (ej: "1", "2")
     */
    String value();
    
    /**
     * Versión del proyecto desde la cual está disponible este endpoint
     */
    String since() default "";
    
    /**
     * Indica si esta versión está en desarrollo/preview
     */
    boolean preview() default false;
}
