package com.mx.core.application.service.role;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mx.core.application.port.in.CreateRoleCommand;
import com.mx.core.application.port.in.UpdateRoleCommand;
import com.mx.core.application.port.out.RoleRepositoryPort;
import com.mx.core.domain.model.Role;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService Tests")
class RoleServiceTest {

    @Mock
    private RoleRepositoryPort roleRepository;

    @InjectMocks
    private RoleService roleService;

    private UUID roleId;
    private Role sampleRole;

    @BeforeEach
    void setUp() {
        roleId = UUID.randomUUID();
        sampleRole = new Role(
                roleId,
                "ROLE_MODERATOR",
                "Moderator role",
                Set.of("READ_POSTS", "EDIT_POSTS")
        );
    }

    @Test
    @DisplayName("Should get role by ID successfully")
    void shouldGetRoleByIdSuccessfully() {
        // Given
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(sampleRole));

        // When
        Role result = roleService.getById(roleId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(roleId);
        assertThat(result.getName()).isEqualTo("ROLE_MODERATOR");
        verify(roleRepository).findById(roleId);
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when role not found by ID")
    void shouldThrowExceptionWhenRoleNotFoundById() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(roleRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.getById(nonExistentId))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("Role not found with id:");
        verify(roleRepository).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should list all roles successfully")
    void shouldListAllRolesSuccessfully() {
        // Given
        Role role2 = new Role(
                UUID.randomUUID(),
                "ROLE_VIEWER",
                "Viewer role",
                Set.of("READ_POSTS")
        );
        when(roleRepository.findAll()).thenReturn(List.of(sampleRole, role2));

        // When
        List<Role> result = roleService.list();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting("name")
                .containsExactlyInAnyOrder("ROLE_MODERATOR", "ROLE_VIEWER");
        verify(roleRepository).findAll();
    }

    @Test
    @DisplayName("Should create role successfully")
    void shouldCreateRoleSuccessfully() {
        // Given
        CreateRoleCommand command = new CreateRoleCommand(
                "ROLE_EDITOR",
                "Editor role",
                Set.of("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS")
        );
        when(roleRepository.existsByName("ROLE_EDITOR")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Role result = roleService.create(command);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("ROLE_EDITOR");
        assertThat(result.getDescription()).isEqualTo("Editor role");
        assertThat(result.getPermissionKeys()).containsExactlyInAnyOrder("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS");
        verify(roleRepository).existsByName("ROLE_EDITOR");
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    @DisplayName("Should throw RoleDuplicateException when creating role with existing name")
    void shouldThrowExceptionWhenCreatingDuplicateRole() {
        // Given
        CreateRoleCommand command = new CreateRoleCommand(
                "ROLE_MODERATOR",
                "Duplicate role",
                Set.of("READ_POSTS")
        );
        when(roleRepository.existsByName("ROLE_MODERATOR")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> roleService.create(command))
                .isInstanceOf(RoleDuplicateException.class)
                .hasMessageContaining("Role already exists with name:");
        verify(roleRepository).existsByName("ROLE_MODERATOR");
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Should update role successfully")
    void shouldUpdateRoleSuccessfully() {
        // Given
        UpdateRoleCommand command = new UpdateRoleCommand(
                "Updated description",
                Set.of("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS")
        );
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(sampleRole));
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Role result = roleService.update(roleId, command);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(roleId);
        assertThat(result.getName()).isEqualTo("ROLE_MODERATOR"); // name should not change
        assertThat(result.getDescription()).isEqualTo("Updated description");
        assertThat(result.getPermissionKeys()).containsExactlyInAnyOrder("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS");
        verify(roleRepository).findById(roleId);
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when updating non-existent role")
    void shouldThrowExceptionWhenUpdatingNonExistentRole() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        UpdateRoleCommand command = new UpdateRoleCommand(
                "Updated description",
                Set.of("READ_POSTS")
        );
        when(roleRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.update(nonExistentId, command))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("Role not found with id:");
        verify(roleRepository).findById(nonExistentId);
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Should delete role successfully")
    void shouldDeleteRoleSuccessfully() {
        // Given
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(sampleRole));
        doNothing().when(roleRepository).deleteById(roleId);

        // When
        roleService.delete(roleId);

        // Then
        verify(roleRepository).findById(roleId);
        verify(roleRepository).deleteById(roleId);
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when deleting non-existent role")
    void shouldThrowExceptionWhenDeletingNonExistentRole() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(roleRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> roleService.delete(nonExistentId))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("Role not found with id:");
        verify(roleRepository).findById(nonExistentId);
        verify(roleRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("Should return empty list when no roles exist")
    void shouldReturnEmptyListWhenNoRolesExist() {
        // Given
        when(roleRepository.findAll()).thenReturn(List.of());

        // When
        List<Role> result = roleService.list();

        // Then
        assertThat(result).isEmpty();
        verify(roleRepository).findAll();
    }
}
