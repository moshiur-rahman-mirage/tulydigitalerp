package com.moshiur.tulydigital.shared.exception;

import com.moshiur.tulydigital.shared.logging.RequestLoggingFilter;
import com.moshiur.tulydigital.shared.web.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/**
 * Turns exceptions from controllers into {@link ApiResponse} bodies with the right HTTP status,
 * and logs each one once.
 *
 * <p>Client errors (4xx) are logged at WARN without a stack trace and their message is shown to
 * the user. Server errors (5xx) are logged at ERROR with the stack trace; the user only gets a
 * generic message with the request ID, which is also in every log line of that request.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return clientError(HttpStatus.BAD_REQUEST, "Validation failed: " + errors, ex, request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return clientError(HttpStatus.UNAUTHORIZED, "Invalid username or password.", ex, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return clientError(HttpStatus.UNAUTHORIZED, "Authentication required.", ex, request);
    }

    /** Raised by {@code @PreAuthorize} checks inside controllers and services. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return clientError(HttpStatus.FORBIDDEN, "You do not have permission to perform this action.", ex, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, ex.getMessage(), ex, request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiResponse> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        log.warn("{} {} -> 400 BusinessRuleException: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest().body(new ApiResponse(ex.getTransactionKey(), ex.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        return clientError(HttpStatus.NOT_FOUND, ex.getMessage(), ex, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, "The request body is missing or malformed.", ex, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return clientError(HttpStatus.BAD_REQUEST, "Invalid value for parameter '" + ex.getName() + "'.", ex, request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse> handleUploadTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return clientError(HttpStatus.PAYLOAD_TOO_LARGE, "The uploaded file is too large.", ex, request);
    }

    /**
     * Stored-procedure confirmations (GRN, return, sales, payment). Business-rule failures keep
     * the procedure's message; unexpected database failures become a 500.
     */
    @ExceptionHandler(ReturnConfirmationException.class)
    public ResponseEntity<ApiResponse> handleConfirmation(ReturnConfirmationException ex, HttpServletRequest request) {
        var userError = DatabaseErrors.classify(ex);
        if (userError.isPresent()) {
            return clientError(userError.get().status(), userError.get().message(), ex, request);
        }
        if (DatabaseErrors.isDatabaseError(ex)) {
            return serverError(ex, request);
        }
        return clientError(HttpStatus.BAD_REQUEST, ex.getMessage(), ex, request);
    }

    /** Everything else: database errors, Spring MVC errors (404, 405, missing parameter...) and bugs. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleOther(Exception ex, HttpServletRequest request) {
        var userError = DatabaseErrors.classify(ex);
        if (userError.isPresent()) {
            return clientError(userError.get().status(), userError.get().message(), ex, request);
        }
        if (ex instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            String detail = errorResponse.getBody().getDetail();
            return clientError(errorResponse.getStatusCode(), detail != null ? detail : "Bad request.", ex, request);
        }
        return serverError(ex, request);
    }

    private ResponseEntity<ApiResponse> clientError(HttpStatusCode status, String message, Exception ex,
                                                    HttpServletRequest request) {
        log.warn("{} {} -> {} {}: {}", request.getMethod(), request.getRequestURI(), status.value(),
                ex.getClass().getSimpleName(), message);
        return ResponseEntity.status(status).body(new ApiResponse("", message));
    }

    private ResponseEntity<ApiResponse> serverError(Exception ex, HttpServletRequest request) {
        HttpStatusCode status = ex instanceof ErrorResponse errorResponse
                ? errorResponse.getStatusCode()
                : HttpStatus.INTERNAL_SERVER_ERROR;
        log.error("{} {} -> {} unhandled exception", request.getMethod(), request.getRequestURI(), status.value(), ex);
        String message = "An unexpected error occurred. Reference: " + RequestLoggingFilter.currentRequestId();
        return ResponseEntity.status(status).body(new ApiResponse("", message));
    }
}
