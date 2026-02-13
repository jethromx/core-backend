package com.mx.core.interfaces.rest.dto;

import java.util.UUID;

import com.mx.core.domain.model.Role;

public record RoleResponse(
        UUID id,
        String name,
        String description
) {
    public static RoleResponse fromDomain(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription()
        );
    }
}
