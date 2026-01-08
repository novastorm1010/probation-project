package com.vncdc.probation.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(ResourceAlreadyExistsException ex, Locale locale) {
        return build(HttpStatus.CONFLICT,
                ex.getMessage(),
                "The resource already exists");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, Locale locale) {

        return build(HttpStatus.NOT_FOUND,
                ex.getMessage(),
                "The requested resource was not found");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, Locale locale) {

        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                "Unexpected error");
    }

    @ExceptionHandler(BussinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(Exception ex, Locale locale) {

        return build(HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                "Request is invalid, please check again");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status,
                                                String message,
                                                String description) {

        return ResponseEntity.status(status).body(
                ErrorResponse.builder()
                        .code(status.value())
                        .message(message)
                        .description(description)
                        .build()
        );
    }
}
