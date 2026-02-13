package com.mx.core.domain.model;

import java.util.Set;
import java.util.UUID;

public class Role {

    private final UUID id;
    private final String name;
    private final String description;
    private final Set<String> permissionKeys;

    public Role(UUID id, String name, String description, Set<String> permissionKeys) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.permissionKeys = permissionKeys;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Set<String> getPermissionKeys() { return permissionKeys; }
}
