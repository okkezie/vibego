package com.vibego.logistics.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * Configures a STOMP-over-WebSocket message broker.
 *
 * <ul>
 *   <li><b>Endpoint:</b> {@code /ws} — clients connect here (with SockJS fallback).</li>
 *   <li><b>Destination prefixes:</b>
 *     <ul>
 *       <li>{@code /topic/...} — broadcast topics</li>
 *       <li>{@code /queue/...} — user-specific queues (routed via {@code /user/queue/...})</li>
 *     </ul>
 *   </li>
 *   <li><b>App prefix:</b> {@code /app} — for client-to-server messages (not used currently).</li>
 * </ul>
 *
 * The JWT token is extracted from the {@code token} query parameter during the
 * WebSocket handshake and stored as the {@code Principal} name so that
 * {@code SimpMessagingTemplate.convertAndSendToUser(username, ...)} works correctly.
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtUtil jwtUtil;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Clients subscribe to /topic/* (broadcast) and /user/queue/* (personal)
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        // Enables /user/queue/... routing
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new WebSocketAuthHandshakeHandler())
                .addInterceptors(jwtHandshakeInterceptor())
                .withSockJS();

        // Also register a plain WebSocket endpoint (no SockJS) for native WS clients
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new WebSocketAuthHandshakeHandler())
                .addInterceptors(jwtHandshakeInterceptor());
    }

    /**
     * Extracts the JWT from the {@code ?token=<jwt>} query parameter during the
     * HTTP upgrade handshake. The validated username is stored in the session
     * attributes so Spring can create a {@code Principal} for user-targeted messaging.
     */
    private HandshakeInterceptor jwtHandshakeInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                           WebSocketHandler wsHandler, Map<String, Object> attributes) {
                String token = null;

                // Try query parameter first
                if (request instanceof ServletServerHttpRequest servletRequest) {
                    token = servletRequest.getServletRequest().getParameter("token");
                }

                // Fallback: try to parse from the URI query string directly
                if (token == null && request.getURI().getQuery() != null) {
                    for (String param : request.getURI().getQuery().split("&")) {
                        if (param.startsWith("token=")) {
                            token = param.substring("token=".length());
                            break;
                        }
                    }
                }

                if (token != null) {
                    try {
                        String username = jwtUtil.extractUsername(token);
                        if (jwtUtil.validateToken(token, username)) {
                            attributes.put("username", username);
                            log.debug("WebSocket handshake authenticated for user: {}", username);
                            return true;
                        }
                    } catch (Exception e) {
                        log.warn("WebSocket handshake JWT validation failed: {}", e.getMessage());
                    }
                }

                // Allow unauthenticated connections (they just won't receive user-specific messages)
                log.debug("WebSocket handshake without valid JWT — anonymous connection");
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                       WebSocketHandler wsHandler, Exception exception) {
                // no-op
            }
        };
    }
}