package com.mx.core.application.port.in;

import com.mx.core.domain.model.UserStatus;

public record UpdateUserCommand(
        String firstName,
        String lastName,
        UserStatus status
) {}
