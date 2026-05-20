package com.cinema.shared.infrastructure;

import com.cinema.booking.domain.ReservationNotCancellableException;
import com.cinema.payment.domain.PaymentNotCancellableException;
import com.cinema.shared.domain.AuthenticationException;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.InfrastructureException;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler mapping domain exceptions to standardised HTTP error responses.
 *
 * <p>Spring Security handlers (AuthenticationException, AccessDeniedException) will be
 * re-added when spring-boot-starter-security is restored in the Identity Context phase.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            ValidationException ex, HttpServletRequest request) {
        List<ViolationDto> violations = ex.getViolations().stream()
            .map(v -> new ViolationDto(v.field(), v.message()))
            .collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErrorResponse(
            Instant.now(), HttpStatus.UNPROCESSABLE_ENTITY.value(),
            "Validation Failed", ex.getMessage(), violations, request.getRequestURI()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
            Instant.now(), HttpStatus.NOT_FOUND.value(),
            "Not Found", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            AuthenticationException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(
            Instant.now(), HttpStatus.UNAUTHORIZED.value(),
            "Unauthorized", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorResponse> handleAuthorization(
            AuthorizationException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
            Instant.now(), HttpStatus.FORBIDDEN.value(),
            "Forbidden", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
            ConflictException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
            Instant.now(), HttpStatus.CONFLICT.value(),
            "Conflict", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(ReservationNotCancellableException.class)
    public ResponseEntity<ErrorResponse> handleReservationNotCancellable(
            ReservationNotCancellableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
            Instant.now(), HttpStatus.CONFLICT.value(),
            "Conflict", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(PaymentNotCancellableException.class)
    public ResponseEntity<ErrorResponse> handlePaymentNotCancellable(
            PaymentNotCancellableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
            Instant.now(), HttpStatus.CONFLICT.value(),
            "Conflict", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(InfrastructureException.class)
    public ResponseEntity<ErrorResponse> handleInfrastructure(
            InfrastructureException ex, HttpServletRequest request) {
        log.error("Infrastructure error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
            Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error", "An internal error occurred. Please try again later.",
            List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ViolationDto> violations = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getField).distinct()
            .map(field -> {
                String msg = ex.getBindingResult().getFieldErrors(field).stream()
                    .map(FieldError::getDefaultMessage).collect(Collectors.joining("; "));
                return new ViolationDto(field, msg);
            }).collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErrorResponse(
            Instant.now(), HttpStatus.UNPROCESSABLE_ENTITY.value(),
            "Validation Failed", "Request validation failed", violations, request.getRequestURI()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
            Instant.now(), HttpStatus.BAD_REQUEST.value(),
            "Bad Request", "Malformed or unreadable request body", List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            org.springframework.web.servlet.resource.NoResourceFoundException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
            Instant.now(), HttpStatus.NOT_FOUND.value(),
            "Not Found", ex.getMessage(), List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
            Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error", "An unexpected error occurred", List.of(), request.getRequestURI()));
    }

    public record ErrorResponse(
        Instant timestamp, int status, String error,
        String message, List<ViolationDto> violations, String path) {}

    public record ViolationDto(String field, String message) {}
}
