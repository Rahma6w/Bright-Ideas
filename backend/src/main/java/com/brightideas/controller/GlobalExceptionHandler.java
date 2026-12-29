package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (GlobalExceptionHandler) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.ApiError;
import com.brightideas.service.ConflictException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.util.LinkedHashMap;
import java.util.Map;

/** Every error leaves the API as { "message": "...", "errors": { field: message } }. */
@RestControllerAdvice
/** Définition de class GlobalExceptionHandler. */
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ConflictException.class)
    /** Méthode conflict : exécute cette opération métier. */
    public ResponseEntity<ApiError> conflict(ConflictException ex) {
        return reply(HttpStatus.CONFLICT, ex.getMessage(), Map.of(ex.getField(), ex.getMessage()));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    /** Méthode duplicate : exécute cette opération métier. */
    public ResponseEntity<ApiError> duplicate(DuplicateKeyException ex) {
        return reply(HttpStatus.CONFLICT, "That was already saved. Please refresh and try again.", Map.of());
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    /** Méthode databaseDown : exécute cette opération métier. */
    public ResponseEntity<ApiError> databaseDown(DataAccessResourceFailureException ex) {
        log.error("MongoDB is not reachable", ex);
        return reply(HttpStatus.SERVICE_UNAVAILABLE, "The database is not available. Please try again shortly.", Map.of());
    }

    @ExceptionHandler(Exception.class)
    /** Méthode unexpected : exécute cette opération métier. */
    public ResponseEntity<ApiError> unexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong.", Map.of());
    }

    @Override
    /** Méthode handleMethodArgumentNotValid : exécute cette opération métier. */
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(status).body(new ApiError("Please check the highlighted fields.", errors));
    }

    @Override
    /** Méthode handleMaxUploadSizeExceededException : exécute cette opération métier. */
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(new ApiError("Files must be 20 MB or smaller.", Map.of()));
    }

    /** All other framework errors, including the ResponseStatusException thrown by the services. */
    @Override
    /** Méthode handleExceptionInternal : exécute cette opération métier. */
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex instanceof ResponseStatusException error && error.getReason() != null ? error.getReason() : "The request could not be processed.";
        return new ResponseEntity<>(new ApiError(message, Map.of()), headers, status);
    }

    /** Méthode reply : exécute cette opération métier. */
    private static ResponseEntity<ApiError> reply(HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ApiError(message, errors));
    }
}
