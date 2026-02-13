package com.mx.core.interfaces.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mx.core.application.port.in.RoleUseCase;
import com.mx.core.application.service.role.RoleDuplicateException;
import com.mx.core.application.service.role.RoleNotFoundException;
import com.mx.core.domain.model.Role;
import com.mx.core.interfaces.exception.GlobalExceptionHandler;
import com.mx.core.interfaces.rest.dto.CreateRoleRequest;
import com.mx.core.interfaces.rest.dto.UpdateRoleRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleController Tests")
class RoleControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private RoleUseCase roleUseCase;

    @InjectMocks
    private RoleController roleController;

    private UUID roleId;
    private Role sampleRole;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(roleController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        roleId = UUID.randomUUID();
        sampleRole = new Role(
                roleId,
                "ROLE_MODERATOR",
                "Moderator role",
                Set.of("READ_POSTS", "EDIT_POSTS")
        );
    }

    @Test
    @DisplayName("Should create role successfully")
    void shouldCreateRoleSuccessfully() throws Exception {
        // Given
        CreateRoleRequest request = new CreateRoleRequest(
                "ROLE_EDITOR",
                "Editor role",
                Set.of("READ_POSTS", "EDIT_POSTS")
        );
        Role createdRole = new Role(
                UUID.randomUUID(),
                "ROLE_EDITOR",
                "Editor role",
                Set.of("READ_POSTS", "EDIT_POSTS")
        );
        when(roleUseCase.create(any())).thenReturn(createdRole);

        // When & Then
        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("ROLE_EDITOR"))
                .andExpect(jsonPath("$.description").value("Editor role"))
                .andExpect(jsonPath("$.permissionKeys").isArray());

        verify(roleUseCase).create(any());
    }

    @Test
    @DisplayName("Should return 400 when creating role with invalid data")
    void shouldReturn400WhenCreatingRoleWithInvalidData() throws Exception {
        // Given - name is blank
        CreateRoleRequest request = new CreateRoleRequest(
                "",
                "Editor role",
                Set.of("READ_POSTS")
        );

        // When & Then
        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(roleUseCase, never()).create(any());
    }

    @Test
    @DisplayName("Should return 409 when creating duplicate role")
    void shouldReturn409WhenCreatingDuplicateRole() throws Exception {
        // Given
        CreateRoleRequest request = new CreateRoleRequest(
                "ROLE_MODERATOR",
                "Duplicate role",
                Set.of("READ_POSTS")
        );
        when(roleUseCase.create(any())).thenThrow(new RoleDuplicateException("Role already exists"));

        // When & Then
        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(roleUseCase).create(any());
    }

    @Test
    @DisplayName("Should list all roles successfully")
    void shouldListAllRolesSuccessfully() throws Exception {
        // Given
        Role role2 = new Role(
                UUID.randomUUID(),
                "ROLE_VIEWER",
                "Viewer role",
                Set.of("READ_POSTS")
        );
        when(roleUseCase.list()).thenReturn(List.of(sampleRole, role2));

        // When & Then
        mockMvc.perform(get("/api/v1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[1].name").exists());

        verify(roleUseCase).list();
    }

    @Test
    @DisplayName("Should get role by ID successfully")
    void shouldGetRoleByIdSuccessfully() throws Exception {
        // Given
        when(roleUseCase.getById(roleId)).thenReturn(sampleRole);

        // When & Then
        mockMvc.perform(get("/api/v1/roles/{id}", roleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(roleId.toString()))
                .andExpect(jsonPath("$.name").value("ROLE_MODERATOR"))
                .andExpect(jsonPath("$.description").value("Moderator role"));

        verify(roleUseCase).getById(roleId);
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent role")
    void shouldReturn404WhenGettingNonExistentRole() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(roleUseCase.getById(nonExistentId)).thenThrow(new RoleNotFoundException("Role not found"));

        // When & Then
        mockMvc.perform(get("/api/v1/roles/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(roleUseCase).getById(nonExistentId);
    }

    @Test
    @DisplayName("Should update role successfully")
    void shouldUpdateRoleSuccessfully() throws Exception {
        // Given
        UpdateRoleRequest request = new UpdateRoleRequest(
                "Updated description",
                Set.of("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS")
        );
        Role updatedRole = new Role(
                roleId,
                "ROLE_MODERATOR",
                "Updated description",
                Set.of("READ_POSTS", "EDIT_POSTS", "DELETE_POSTS")
        );
        when(roleUseCase.update(eq(roleId), any())).thenReturn(updatedRole);

        // When & Then
        mockMvc.perform(put("/api/v1/roles/{id}", roleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(roleId.toString()))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.permissionKeys").isArray());

        verify(roleUseCase).update(eq(roleId), any());
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent role")
    void shouldReturn404WhenUpdatingNonExistentRole() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        UpdateRoleRequest request = new UpdateRoleRequest(
                "Updated description",
                Set.of("READ_POSTS")
        );
        when(roleUseCase.update(eq(nonExistentId), any())).thenThrow(new RoleNotFoundException("Role not found"));

        // When & Then
        mockMvc.perform(put("/api/v1/roles/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        verify(roleUseCase).update(eq(nonExistentId), any());
    }

    @Test
    @DisplayName("Should delete role successfully")
    void shouldDeleteRoleSuccessfully() throws Exception {
        // Given
        doNothing().when(roleUseCase).delete(roleId);

        // When & Then
        mockMvc.perform(delete("/api/v1/roles/{id}", roleId))
                .andExpect(status().isNoContent());

        verify(roleUseCase).delete(roleId);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent role")
    void shouldReturn404WhenDeletingNonExistentRole() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        doThrow(new RoleNotFoundException("Role not found")).when(roleUseCase).delete(nonExistentId);

        // When & Then
        mockMvc.perform(delete("/api/v1/roles/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(roleUseCase).delete(nonExistentId);
    }

    @Test
    @DisplayName("Should return empty list when no roles exist")
    void shouldReturnEmptyListWhenNoRolesExist() throws Exception {
        // Given
        when(roleUseCase.list()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/v1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(roleUseCase).list();
    }
}
