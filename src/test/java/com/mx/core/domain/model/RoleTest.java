package com.mx.core.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class RoleTest {

    @Test
    void shouldCreateRoleWithAllProperties() {
        UUID id = UUID.randomUUID();
        String name = "ADMIN";
        String description = "Administrator role";
        Set<String> permissions = Set.of("read", "write", "delete");

        Role role = new Role(id, name, description, permissions);

        assertThat(role.getId()).isEqualTo(id);
        assertThat(role.getName()).isEqualTo(name);
        assertThat(role.getDescription()).isEqualTo(description);
        assertThat(role.getPermissionKeys()).containsExactlyInAnyOrder("read", "write", "delete");
    }

    @Test
    void shouldHandleEmptyPermissions() {
        Role role = new Role(
            UUID.randomUUID(),
            "USER",
            "Basic user",
            Set.of()
        );

        assertThat(role.getPermissionKeys()).isEmpty();
    }

    @Test
    void shouldReturnCorrectRoleData() {
        UUID id = UUID.randomUUID();
        Role role = new Role(id, "MANAGER", "Manager role", Set.of("read", "write"));

        assertThat(role.getId()).isEqualTo(id);
        assertThat(role.getName()).isEqualTo("MANAGER");
        assertThat(role.getDescription()).isEqualTo("Manager role");
        assertThat(role.getPermissionKeys()).hasSize(2);
    }
}
