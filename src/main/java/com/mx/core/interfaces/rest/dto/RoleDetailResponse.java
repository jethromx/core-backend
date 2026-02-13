package com.mx.core.interfaces.rest.dto;

import java.util.Set;
import java.util.UUID;

import com.mx.core.domain.model.Role;

public record RoleDetailResponse(
        UUID id,
        String name,
        String description,
        Set<String> permissionKeys
) {
    public static RoleDetailResponse fromDomain(Role role) {
        return new RoleDetailResponse(
                role.getId(),
                role.getName(),
                role.getDescription(),
                role.getPermissionKeys()
        );
    }
}
