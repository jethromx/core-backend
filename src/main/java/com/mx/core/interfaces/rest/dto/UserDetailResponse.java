package com.mx.core.interfaces.rest.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;

public record UserDetailResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        UserStatus status,
        Set<RoleResponse> roles,
        Instant createdAt
) {
    public static UserDetailResponse fromDomain(User user) {
        Set<RoleResponse> roles = user.getRoles().stream()
                .map(RoleResponse::fromDomain)
                .collect(Collectors.toSet());

        return new UserDetailResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getStatus(),
                roles,
                user.getCreatedAt()
        );
    }
}
