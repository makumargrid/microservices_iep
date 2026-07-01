package com.library.books.web;

import com.library.books.exception.BookNotFoundException;
import com.library.books.exception.BookValidationException;
import com.library.common.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class BooksExceptionHandler {

    @ExceptionHandler({BookNotFoundException.class, BookValidationException.class})
    public ResponseEntity<ApiError> handleRuntime(RuntimeException exception, HttpServletRequest request) {
        HttpStatus status = exception instanceof BookNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ApiError(exception.getMessage(), request.getRequestURI(), Instant.now()));
    }
}
