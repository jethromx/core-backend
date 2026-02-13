package com.mx.core.application.port.in;

import java.util.Set;
import java.util.UUID;

public record CreateUserCommand(
        String email,
        String password,
        String firstName,
        String lastName,
        Set<UUID> rolesIds
){}
