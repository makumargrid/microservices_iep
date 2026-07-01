package com.library.common.dto;

public record CreateUserRequest(String username, String fullName, String email, String password, String role) {
}
