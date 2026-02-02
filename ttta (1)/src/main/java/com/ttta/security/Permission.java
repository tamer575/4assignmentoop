package com.ttta.security;

public enum Permission {
    /** View player list and stats. */
    VIEW_USERS,
    /** View full match description (JOINed view). */
    VIEW_MATCH_DETAILS,
    /** Create/delete categories. */
    MANAGE_CATEGORIES,
    /** Assign roles to users. */
    MANAGE_ROLES
}
