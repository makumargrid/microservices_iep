package com.library.common.dto;

public record UserDto(Long id, String username, String fullName, String email, String role) {
}
