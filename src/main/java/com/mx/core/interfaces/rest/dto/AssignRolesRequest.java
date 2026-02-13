package com.mx.core.interfaces.rest.dto;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AssignRolesRequest(
        @NotNull(message = "Role IDs are required")
        @NotEmpty(message = "Role IDs cannot be empty")
        Set<UUID> roleIds
) {}
