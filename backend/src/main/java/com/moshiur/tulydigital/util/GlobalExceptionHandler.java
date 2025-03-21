package com.moshiur.tulydigital.util;

import com.moshiur.tulydigital.model.ApiError;
import org.postgresql.util.PSQLException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.sql.SQLException;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler({
            DataIntegrityViolationException.class,
            UncategorizedSQLException.class,
            PSQLException.class,
            SQLException.class,
            RuntimeException.class,
            Exception.class
    })
    public ResponseEntity<ApiError> handleException(Exception ex) {
        HttpStatus status = determineHttpStatus(ex);
        String userFriendlyMessage = generateUserFriendlyMessage(ex);
        ApiError apiError = new ApiError(userFriendlyMessage);
        return ResponseEntity.status(status).body(apiError);
    }

    private HttpStatus determineHttpStatus(Exception ex) {
        if (ex instanceof DataIntegrityViolationException || ex instanceof UncategorizedSQLException) {
            return HttpStatus.CONFLICT; // 409 Conflict for constraint violations
        } else if (ex instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        } else if (ex instanceof RuntimeException) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }



    private String generateUserFriendlyMessage(Exception ex) {
        if (ex instanceof UncategorizedSQLException) {
            Throwable cause = ex.getCause();
            if (cause instanceof PSQLException) {
                PSQLException psqlEx = (PSQLException) cause;
                String sqlState = psqlEx.getSQLState();
                if ("23505".equals(sqlState)) { // SQL state for unique constraint violation
                    return "A record with the same key already exists.";
                }
                return "A database error occurred: " + psqlEx.getMessage();
            }
            return "An SQL error occurred: " + ex.getMessage();
        } else if (ex instanceof DataIntegrityViolationException) {
            return "A data integrity issue occurred. This might be due to a duplicate record or missing required data.";
        } else if (ex instanceof PSQLException) {
            String sqlState = ((PSQLException) ex).getSQLState();
            if ("23505".equals(sqlState)) {
                return "A record with the same key already exists.";
            }
            return "A database error occurred: " + ex.getMessage();
        } else if (ex instanceof IllegalArgumentException) {
            return ex.getMessage();
        } else {
            return ex.getMessage();
        }
    }

}
