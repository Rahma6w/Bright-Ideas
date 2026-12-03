package com.brightideas.exception;

import org.springframework.http.HttpStatus;

/** Error with a known HTTP status; turned into a JSON problem response by GlobalExceptionHandler. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
