package com.library.users.entity;

public enum UserRole {
    ROLE_USER,
    ROLE_ADMIN;

    public static UserRole fromValue(String value) {
        if (value == null || value.isBlank()) {
            return ROLE_USER;
        }
        return UserRole.valueOf(value.trim().toUpperCase());
    }
}
