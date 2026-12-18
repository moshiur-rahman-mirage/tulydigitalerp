package com.moshiur.tulydigital.shared.exception;

import com.moshiur.tulydigital.shared.web.ApiResponse;

import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle database exceptions and general exceptions
    @ExceptionHandler({
            DataIntegrityViolationException.class,
            UncategorizedSQLException.class,
            PSQLException.class,
            SQLException.class,
            RuntimeException.class,
            Exception.class
    })
    public ResponseEntity<ApiResponse> handleGeneralException(Exception ex) {
        HttpStatus status = determineHttpStatus(ex);
        String message = generateUserFriendlyMessage(ex);
        ApiResponse apiResponse = new ApiResponse("", message);
        return ResponseEntity.status(status).body(apiResponse);
    }

    // Handle Spring Security BadCredentialsException
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse> handleBadCredentials(BadCredentialsException ex) {
        ApiResponse response = new ApiResponse("", "Invalid username or password.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // Handle validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        ApiResponse response = new ApiResponse("", "Validation failed: " + errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    private HttpStatus determineHttpStatus(Exception ex) {
        if (ex instanceof DataIntegrityViolationException || ex instanceof UncategorizedSQLException || ex instanceof PSQLException) {
            return HttpStatus.CONFLICT;
        } else if (ex instanceof IllegalArgumentException || ex instanceof MethodArgumentNotValidException) {
            return HttpStatus.BAD_REQUEST;
        } else if (ex instanceof BadCredentialsException) {
            return HttpStatus.UNAUTHORIZED;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    private String generateUserFriendlyMessage(Exception ex) {
        if (ex instanceof UncategorizedSQLException) {
            Throwable cause = ex.getCause();
            if (cause instanceof PSQLException) {
                PSQLException psqlEx = (PSQLException) cause;
                if ("23505".equals(psqlEx.getSQLState())) {
                    return "A record with the same key already exists.";
                }
                return "A database error occurred: " + psqlEx.getMessage();
            }
            return "An SQL error occurred: " + ex.getMessage();
        } else if (ex instanceof DataIntegrityViolationException) {
            return "A data integrity issue occurred. This might be due to a duplicate record or missing required data.";
        } else if (ex instanceof PSQLException) {
            if ("23505".equals(((PSQLException) ex).getSQLState())) {
                return "A record with the same key already exists.";
            }
            return "A database error occurred: " + ex.getMessage();
        } else if (ex instanceof BadCredentialsException) {
            return "Invalid username or password.";
        } else if (ex instanceof IllegalArgumentException) {
            return ex.getMessage();
        } else if (ex instanceof MethodArgumentNotValidException) {
            return "Validation failed: " + ((MethodArgumentNotValidException) ex).getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));
        } else {
            return "An unexpected error occurred: " + ex.getMessage();
        }
    }
}
