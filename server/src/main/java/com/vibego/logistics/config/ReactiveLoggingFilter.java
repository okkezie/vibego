package com.vibego.logistics.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Reactive logging filter that logs all HTTP requests and responses.
 * Uses async logging to ensure non-blocking operation.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class ReactiveLoggingFilter implements WebFilter {

    private static final String REQUEST_ID = "requestId";
    private static final String START_TIME = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        // Generate unique request ID
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        ServerHttpRequest request = exchange.getRequest();
        
        // Store request ID and start time in exchange attributes
        exchange.getAttributes().put(REQUEST_ID, requestId);
        exchange.getAttributes().put(START_TIME, System.currentTimeMillis());

        // Log incoming request
        logRequest(request, requestId);

        // Create a decorated response to log the response
        ServerHttpResponse decoratedResponse = exchange.getResponse();
        
        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    logResponse(request, decoratedResponse, requestId, exchange);
                })
                .doOnError(throwable -> {
                    logError(request, throwable, requestId, exchange);
                });
    }

    private void logRequest(ServerHttpRequest request, String requestId) {
        String method = request.getMethod().name();
        String path = request.getURI().getPath();
        String query = request.getURI().getQuery();
        String remoteAddress = request.getRemoteAddress() != null 
                ? request.getRemoteAddress().getAddress().getHostAddress() 
                : "unknown";

        log.info("[{}] >>> {} {}{} from {} - Headers: {}",
                requestId,
                method,
                path,
                query != null ? "?" + query : "",
                remoteAddress,
                sanitizeHeaders(request));
    }

    private void logResponse(ServerHttpRequest request, ServerHttpResponse response, 
                            String requestId, ServerWebExchange exchange) {
        Long startTime = exchange.getAttribute(START_TIME);
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
        
        String method = request.getMethod().name();
        String path = request.getURI().getPath();
        int statusCode = response.getStatusCode() != null 
                ? response.getStatusCode().value() 
                : 0;

        log.info("[{}] <<< {} {} - Status: {} - Duration: {}ms",
                requestId,
                method,
                path,
                statusCode,
                duration);
    }

    private void logError(ServerHttpRequest request, Throwable throwable, 
                         String requestId, ServerWebExchange exchange) {
        Long startTime = exchange.getAttribute(START_TIME);
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
        
        String method = request.getMethod().name();
        String path = request.getURI().getPath();

        log.error("[{}] <<< {} {} - Error: {} - Duration: {}ms",
                requestId,
                method,
                path,
                throwable.getMessage(),
                duration,
                throwable);
    }

    private String sanitizeHeaders(ServerHttpRequest request) {
        return request.getHeaders().headerNames().stream()
                .filter(key -> !isSensitiveHeader(key))
                .map(key -> key + "=" + String.join(",", request.getHeaders().get(key)))
                .reduce((a, b) -> a + ", " + b)
                .orElse("none");
    }

    private boolean isSensitiveHeader(String headerName) {
        return headerName.equalsIgnoreCase("Authorization") ||
               headerName.equalsIgnoreCase("Cookie") ||
               headerName.equalsIgnoreCase("Set-Cookie");
    }
}
