package com.vibego.logistics.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * Custom handshake handler that creates a {@link Principal} from the
 * {@code username} attribute set by the JWT handshake interceptor.
 * <p>
 * This allows {@code SimpMessagingTemplate.convertAndSendToUser(username, ...)}
 * to route messages to the correct WebSocket session.
 */
@Slf4j
public class WebSocketAuthHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        String username = (String) attributes.get("username");
        if (username != null) {
            log.debug("Assigning WebSocket principal: {}", username);
            return () -> username;
        }
        return null;
    }
}