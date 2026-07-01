package com.library.library.web;

import com.library.common.dto.ApiError;
import com.library.library.exception.LibraryResourceException;
import com.library.library.exception.LoanNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class LibraryExceptionHandler {

    @ExceptionHandler({LibraryResourceException.class, LoanNotFoundException.class})
    public ResponseEntity<ApiError> handle(RuntimeException exception, HttpServletRequest request) {
        HttpStatus status = exception instanceof LoanNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(status).body(new ApiError(exception.getMessage(), request.getRequestURI(), Instant.now()));
    }
}
