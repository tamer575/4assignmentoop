package com.ttta.security;

public enum Role {
    PLAYER,
    EDITOR,
    MANAGER,
    ADMIN;

    /**
     * Parses role from DB/string, defaults to PLAYER on error.
     */
    public static Role fromDb(String value) {
        if (value == null || value.isBlank()) {
            return PLAYER;
        }
        try {
            return Role.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return PLAYER;
        }
    }

    public static boolean isValid(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            Role.valueOf(value.trim().toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
