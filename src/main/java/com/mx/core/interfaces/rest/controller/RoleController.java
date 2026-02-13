package com.mx.core.interfaces.rest.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.port.in.CreateRoleCommand;
import com.mx.core.application.port.in.RoleUseCase;
import com.mx.core.application.port.in.UpdateRoleCommand;
import com.mx.core.domain.model.Role;
import com.mx.core.interfaces.rest.dto.CreateRoleRequest;
import com.mx.core.interfaces.rest.dto.RoleDetailResponse;
import com.mx.core.interfaces.rest.dto.UpdateRoleRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleUseCase roleUseCase;

    public RoleController(RoleUseCase roleUseCase) {
        this.roleUseCase = roleUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDetailResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        CreateRoleCommand command = new CreateRoleCommand(
                request.name(),
                request.description(),
                request.permissionKeys()
        );

        Role role = roleUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RoleDetailResponse.fromDomain(role));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<RoleDetailResponse>> listRoles() {
        List<RoleDetailResponse> roles = roleUseCase.list().stream()
                .map(RoleDetailResponse::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<RoleDetailResponse> getRoleById(@PathVariable UUID id) {
        Role role = roleUseCase.getById(id);
        return ResponseEntity.ok(RoleDetailResponse.fromDomain(role));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDetailResponse> updateRole(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateRoleRequest request) {

        UpdateRoleCommand command = new UpdateRoleCommand(
                request.description(),
                request.permissionKeys()
        );

        Role role = roleUseCase.update(id, command);
        return ResponseEntity.ok(RoleDetailResponse.fromDomain(role));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRole(@PathVariable UUID id) {
        roleUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
