package com.vibego.logistics.handler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Base handler class providing common validation utilities.
 */
@RequiredArgsConstructor
@Slf4j
public abstract class BaseHandler {

    protected final Validator validator;

    /**
     * Validates a DTO using Jakarta Bean Validation.
     * Returns a Mono error if validation fails.
     */
    protected <T> Mono<T> validate(T dto) {
        if (dto == null) {
            return Mono.error(new IllegalArgumentException("Request body is required"));
        }
        Set<ConstraintViolation<T>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            String errorMessage = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));
            log.warn("Validation failed: {}", errorMessage);
            return Mono.error(new IllegalArgumentException(errorMessage));
        }
        return Mono.just(dto);
    }

    /**
     * Validates a required path variable.
     */
    protected Mono<String> validateRequiredPath(ServerRequest request, String name) {
        try {
            String value = request.pathVariable(name);
            if (value == null || value.isBlank()) {
                return Mono.error(new IllegalArgumentException(name + " is required"));
            }
            return Mono.just(value);
        } catch (IllegalArgumentException e) {
            return Mono.error(new IllegalArgumentException(name + " is required"));
        }
    }

    /**
     * Validates a required query parameter.
     */
    protected Mono<String> validateRequiredParam(ServerRequest request, String name) {
        return request.queryParam(name)
                .map(Mono::just)
                .orElse(Mono.error(new IllegalArgumentException(name + " parameter is required")));
    }
}
