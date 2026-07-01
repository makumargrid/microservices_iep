package com.library.common.dto;

public record AuthResponse(String token, String tokenType, long expiresInSeconds, Long userId, String username, String role) {
}
