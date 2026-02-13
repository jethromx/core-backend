package com.mx.core.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {

    private User user;
    private Role role1;
    private Role role2;

    @BeforeEach
    void setUp() {
        role1 = new Role(UUID.randomUUID(), "USER", "User role", Set.of("read"));
        role2 = new Role(UUID.randomUUID(), "ADMIN", "Admin role", Set.of("read", "write"));
        
        user = new User(
            UUID.randomUUID(),
            "test@example.com",
            "hashed-password",
            "John",
            "Doe",
            UserStatus.ACTIVE,
            new HashSet<>(Set.of(role1)),
            Instant.now()
        );
    }

    @Test
    void shouldBeActiveWhenStatusIsActive() {
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void shouldNotBeActiveWhenStatusIsDisabled() {
        user.disable();
        assertThat(user.isActive()).isFalse();
        assertThat(user.getStatus()).isEqualTo(UserStatus.DISABLED);
    }

    @Test
    void shouldActivateUser() {
        user.disable();
        user.activate();
        
        assertThat(user.isActive()).isTrue();
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void shouldChangePassword() {
        String newPassword = "new-hashed-password";
        
        user.changePassword(newPassword);
        
        assertThat(user.getPasswordHash()).isEqualTo(newPassword);
    }

    @Test
    void shouldFailToChangePasswordWithNull() {
        assertThatThrownBy(() -> user.changePassword(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Password hash cannot be empty");
    }

    @Test
    void shouldFailToChangePasswordWithBlank() {
        assertThatThrownBy(() -> user.changePassword("   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Password hash cannot be empty");
    }

    @Test
    void shouldAssignRole() {
        user.assignRole(role2);
        
        assertThat(user.getRoles()).hasSize(2);
        assertThat(user.hasRole("ADMIN")).isTrue();
    }

    @Test
    void shouldAssignMultipleRoles() {
        Set<Role> newRoles = Set.of(role2);
        
        user.assignRoles(newRoles);
        
        assertThat(user.getRoles()).hasSize(1);
        assertThat(user.hasRole("ADMIN")).isTrue();
        assertThat(user.hasRole("USER")).isFalse();
    }

    @Test
    void shouldRemoveRole() {
        user.assignRole(role2);
        
        user.removeRole(role2);
        
        assertThat(user.getRoles()).hasSize(1);
        assertThat(user.hasRole("ADMIN")).isFalse();
    }

    @Test
    void shouldCheckIfUserHasRole() {
        assertThat(user.hasRole("USER")).isTrue();
        assertThat(user.hasRole("ADMIN")).isFalse();
    }

    @Test
    void shouldCheckRoleCaseInsensitive() {
        assertThat(user.hasRole("user")).isTrue();
        assertThat(user.hasRole("User")).isTrue();
        assertThat(user.hasRole("USER")).isTrue();
    }

    @Test
    void shouldReturnImmutableRolesSet() {
        Set<Role> roles = user.getRoles();
        
        assertThatThrownBy(() -> roles.add(role2))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldReturnCorrectUserData() {
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getPasswordHash()).isEqualTo("hashed-password");
        assertThat(user.getId()).isNotNull();
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldHandleNullRolesInConstructor() {
        User userWithNoRoles = new User(
            UUID.randomUUID(),
            "test@example.com",
            "hashed-password",
            "John",
            "Doe",
            UserStatus.ACTIVE,
            null,
            Instant.now()
        );
        
        assertThat(userWithNoRoles.getRoles()).isEmpty();
        assertThat(userWithNoRoles.hasRole("ADMIN")).isFalse();
    }
}
