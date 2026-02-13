package com.mx.core.interfaces.rest.controller;

import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.application.port.in.CreateUserCommand;
import com.mx.core.application.port.in.UpdateUserCommand;
import com.mx.core.application.port.in.UserUseCase;
import com.mx.core.domain.model.User;
import com.mx.core.interfaces.rest.dto.AssignRolesRequest;
import com.mx.core.interfaces.rest.dto.CreateUserRequest;
import com.mx.core.interfaces.rest.dto.PageResponse;
import com.mx.core.interfaces.rest.dto.UpdateUserRequest;
import com.mx.core.interfaces.rest.dto.UserDetailResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserUseCase userUseCase;

    public UserController(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDetailResponse> getCurrentUser(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        User user = userUseCase.me(userId);
        return ResponseEntity.ok(UserDetailResponse.fromDomain(user));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserDetailResponse>> searchUsers(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = new PageRequest(page, size);
        PageResult<User> result;

        // Si hay filtros específicos, usar búsqueda con filtros
        if (email != null || status != null) {
            com.mx.core.domain.model.UserStatus userStatus = null;
            if (status != null) {
                try {
                    userStatus = com.mx.core.domain.model.UserStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Invalid status. Valid values: ACTIVE, DISABLED");
                }
            }
            result = userUseCase.searchWithFilters(query, email, userStatus, pageRequest);
        } else {
            result = userUseCase.search(query, pageRequest);
        }

        var content = result.items().stream()
                .map(UserDetailResponse::fromDomain)
                .collect(Collectors.toList());

        PageResponse<UserDetailResponse> response = PageResponse.of(
                content,
                result.page(),
                result.size(),
                result.total()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDetailResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        CreateUserCommand command = new CreateUserCommand(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.roleIds()
        );

        User user = userUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserDetailResponse.fromDomain(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDetailResponse> getUserById(@PathVariable UUID id) {
        User user = userUseCase.getById(id);
        return ResponseEntity.ok(UserDetailResponse.fromDomain(user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDetailResponse> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {

        UpdateUserCommand command = new UpdateUserCommand(
                request.firstName(),
                request.lastName(),
                request.status()
        );

        User user = userUseCase.update(id, command);
        return ResponseEntity.ok(UserDetailResponse.fromDomain(user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> disableUser(@PathVariable UUID id) {
        userUseCase.disable(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDetailResponse> assignRoles(
            @PathVariable UUID id,
            @Valid @RequestBody AssignRolesRequest request) {

        User user = userUseCase.assignRoles(id, request.roleIds());
        return ResponseEntity.ok(UserDetailResponse.fromDomain(user));
    }
}
