package com.mx.core.application.port.in;

import java.util.Set;

public record UpdateRoleCommand(
        String description,
        Set<String> permissionKeys
) {}
