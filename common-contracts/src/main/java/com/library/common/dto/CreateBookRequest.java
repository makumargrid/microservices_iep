package com.library.common.dto;

public record CreateBookRequest(String isbn, String title, String author, int totalCopies) {
}
