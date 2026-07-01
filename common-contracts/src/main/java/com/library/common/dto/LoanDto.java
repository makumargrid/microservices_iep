package com.library.common.dto;

import java.time.Instant;

public record LoanDto(Long id,
                      Long userId,
                      Long bookId,
                      String userName,
                      String bookTitle,
                      String status,
                      Instant borrowedAt,
                      Instant returnedAt) {
}
