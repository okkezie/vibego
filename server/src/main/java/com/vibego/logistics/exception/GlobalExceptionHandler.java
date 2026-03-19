package com.vibego.logistics.exception;

import com.vibego.logistics.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for reactive WebFlux application.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleAuthenticationException(AuthenticationException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure(ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED));
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleProfileNotFoundException(ProfileNotFoundException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure(ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleDuplicateResourceException(DuplicateResourceException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure(ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleResourceNotFoundException(ResourceNotFoundException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure(ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleAccessDeniedException(AccessDeniedException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure("Access denied: " + ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(RuntimeException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleRuntimeException(RuntimeException ex, ServerWebExchange exchange) {
        ApiResponse<Void> response = ApiResponse.failure(ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleValidationExceptions(ServerWebInputException ex) {
        ApiResponse<Void> response = ApiResponse.failure("Validation failed: " + ex.getMessage(), null);
        return Mono.just(new ResponseEntity<>(response, HttpStatus.BAD_REQUEST));
    }
}

