package com.mx.core.interfaces.rest.controller.lottery;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Controller temporal para diagnóstico de permisos de lotería.
 * ELIMINAR DESPUÉS DE RESOLVER EL PROBLEMA.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/debug")
@RequiredArgsConstructor
@Tag(name = "Lottery Debug", description = "Diagnóstico temporal - ELIMINAR EN PRODUCCIÓN")
public class LotteryDebugController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/permissions")
    @Operation(summary = "Verificar permisos de lotería en BD")
    public Map<String, Object> checkPermissions() {
        log.info("Checking lottery permissions in database");

        // Verificar permisos de lottery
        List<Map<String, Object>> lotteryPermissions = jdbcTemplate.queryForList(
            "SELECT id, name, description FROM permissions WHERE name LIKE 'lottery.%' ORDER BY name"
        );

        // Verificar permisos del rol ADMIN
        List<Map<String, Object>> adminPermissions = jdbcTemplate.queryForList(
            """
            SELECT r.name as role_name, p.name as permission_name 
            FROM roles r
            JOIN role_permissions rp ON r.id = rp.role_id
            JOIN permissions p ON p.id = rp.permission_id
            WHERE r.name = 'ADMIN' AND p.name LIKE 'lottery.%'
            ORDER BY p.name
            """
        );

        // Verificar migraciones de Flyway
        List<Map<String, Object>> flywayHistory = jdbcTemplate.queryForList(
            "SELECT version, description, type, installed_on, success FROM flyway_schema_history WHERE version = '7'"
        );

        // Contar todos los permisos del ADMIN
        Integer adminTotalPermissions = jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*) FROM role_permissions rp
            JOIN roles r ON r.id = rp.role_id
            WHERE r.name = 'ADMIN'
            """,
            Integer.class
        );

        return Map.of(
            "lotteryPermissions", lotteryPermissions,
            "lotteryPermissionsCount", lotteryPermissions.size(),
            "adminLotteryPermissions", adminPermissions,
            "adminLotteryPermissionsCount", adminPermissions.size(),
            "adminTotalPermissions", adminTotalPermissions,
            "flywayMigrationV7", flywayHistory,
            "migrationApplied", !flywayHistory.isEmpty(),
            "status", adminPermissions.size() == 3 ? "✅ OK - ADMIN tiene todos los permisos" : "❌ ERROR - Faltan permisos"
        );
    }

    @GetMapping("/fix-permissions")
    @Operation(summary = "Agregar permisos de lotería manualmente")
    public Map<String, Object> fixPermissions() {
        log.warn("Manually adding lottery permissions - this should only be used in development!");

        try {
            // Insertar permisos
            jdbcTemplate.execute("""
                INSERT INTO permissions (id, name, description, created_at) VALUES
                (gen_random_uuid(), 'lottery.read', 'Consultar sorteos de lotería', NOW()),
                (gen_random_uuid(), 'lottery.sync', 'Sincronizar sorteos desde sitio oficial', NOW()),
                (gen_random_uuid(), 'lottery.analyze', 'Realizar análisis estadísticos', NOW())
                ON CONFLICT (name) DO NOTHING
                """);

            // Asignar permisos al rol ADMIN
            int adminAssigned = jdbcTemplate.update("""
                INSERT INTO role_permissions (role_id, permission_id)
                SELECT r.id, p.id
                FROM roles r
                CROSS JOIN permissions p
                WHERE r.name = 'ADMIN'
                  AND p.name IN ('lottery.read', 'lottery.sync', 'lottery.analyze')
                ON CONFLICT DO NOTHING
                """);

            // Asignar permiso de lectura al rol USER
            int userAssigned = jdbcTemplate.update("""
                INSERT INTO role_permissions (role_id, permission_id)
                SELECT r.id, p.id
                FROM roles r
                CROSS JOIN permissions p
                WHERE r.name = 'USER'
                  AND p.name = 'lottery.read'
                ON CONFLICT DO NOTHING
                """);

            return Map.of(
                "success", true,
                "message", "Permisos agregados correctamente",
                "adminPermissionsAssigned", adminAssigned,
                "userPermissionsAssigned", userAssigned,
                "nextStep", "Hacer login de nuevo para obtener token con permisos actualizados"
            );

        } catch (Exception e) {
            log.error("Error fixing permissions: {}", e.getMessage(), e);
            return Map.of(
                "success", false,
                "error", e.getMessage(),
                "message", "Error al agregar permisos. Ver logs para detalles."
            );
        }
    }
}

