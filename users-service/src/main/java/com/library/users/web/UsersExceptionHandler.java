package com.library.users.web;

import com.library.common.dto.ApiError;
import com.library.users.exception.UserNotFoundException;
import com.library.users.exception.UserValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class UsersExceptionHandler {

    @ExceptionHandler({UserNotFoundException.class, UserValidationException.class})
    public ResponseEntity<ApiError> handleRuntime(RuntimeException exception, HttpServletRequest request) {
        HttpStatus status = exception instanceof UserNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ApiError(exception.getMessage(), request.getRequestURI(), Instant.now()));
    }
}
