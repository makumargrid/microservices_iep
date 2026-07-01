package com.library.common.dto;

import java.time.Instant;

public record ApiError(String message, String path, Instant timestamp) {
}
