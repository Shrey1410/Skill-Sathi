package com.skillsathi.backend.auth.exception;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.validation.ConstraintViolationException;

/**
 * TO-DO: Make this Exception Handler specific to this Package only 
 * com.skillsathi.backend.auth package only.
 * AuthGlobalExceptionHandler
 */
@RestControllerAdvice
public class AuthGlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(AuthGlobalExceptionHandler.class);

    public record ApiErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String errorMessage,
            List<String> fieldErrorsMessages) {
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthException(AuthException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), List.of());
    }

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidFileException(InvalidFileException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), List.of());
    }

    /** Handles constraint violations raised by method-level @Validated. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        List<String> fieldErrors = exception.getConstraintViolations().stream()
                .map(constraintViolation -> constraintViolation.getMessage())
                .toList();
        return error(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    /** Handles invalid @RequestBody DTO fields annotated with @Valid. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception) {
        List<String> fieldErrors = exception.getBindingResult().getAllErrors().stream()
                .map((x) -> x.getDefaultMessage()).collect(Collectors.toList());
        return error(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneralException(Exception exception) {
        logger.error("Unhandled request failure", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", List.of());
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String message, List<String> fieldErrorsMessage) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                fieldErrorsMessage);
        return new ResponseEntity<ApiErrorResponse>(body, status);
    }

}