package com.mx.core.infrastructure.auditing;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Implementation of AuditorAware for Spring Data JPA Auditing.
 * Extracts the current user ID from the JWT token in SecurityContext.
 * 
 * This is used to automatically populate createdBy and updatedBy fields
 * in entities that extend Auditable.
 */
@Component
public class AuditorAwareImpl implements AuditorAware<UUID> {

    @Override
    public Optional<UUID> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        // Anonymous users (not authenticated)
        if ("anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.empty();
        }

        try {
            // Extract user ID from JWT claims
            // The principal is set by JwtAuthenticationFilter as the user ID (subject)
            String userId = authentication.getName();
            return Optional.of(UUID.fromString(userId));
        } catch (IllegalArgumentException e) {
            // If parsing fails, return empty
            return Optional.empty();
        }
    }
}
