package com.library.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class LibraryResourceException extends RuntimeException {

    public LibraryResourceException(String message) {
        super(message);
    }

    public LibraryResourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
