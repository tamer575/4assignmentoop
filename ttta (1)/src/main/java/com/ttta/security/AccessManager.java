package com.ttta.security;

import java.util.EnumSet;
import java.util.Map;

public final class AccessManager {
    private static final AccessManager INSTANCE = new AccessManager();

    private final Map<Role, EnumSet<Permission>> rolePermissions = Map.of(
        Role.PLAYER, EnumSet.noneOf(Permission.class),
        Role.EDITOR, EnumSet.of(Permission.MANAGE_CATEGORIES),
        Role.MANAGER, EnumSet.of(Permission.VIEW_USERS, Permission.VIEW_MATCH_DETAILS),
        Role.ADMIN, EnumSet.allOf(Permission.class)
    );

    /**
     * Singleton to centralize access rules.
     */
    private AccessManager() {}

    public static AccessManager getInstance() {
        return INSTANCE;
    }

    /**
     * Checks if a role has a permission.
     */
    public boolean can(Role role, Permission permission) {
        return rolePermissions.getOrDefault(role, EnumSet.noneOf(Permission.class)).contains(permission);
    }
}
