package com.mx.core.application.port.in;

import java.util.Set;

public record CreateRoleCommand(
        String name,
        String description,
        Set<String> permissionKeys
) {}
