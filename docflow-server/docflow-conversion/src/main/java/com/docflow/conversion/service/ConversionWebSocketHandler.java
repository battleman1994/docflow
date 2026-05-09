package com.docflow.conversion.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ConversionWebSocketHandler extends TextWebSocketHandler {

    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = getUserId(session);
        if (userId != null) {
            userSessions.put(userId, session);
            log.debug("WebSocket connected: userId={}", userId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = getUserId(session);
        if (userId != null) {
            userSessions.remove(userId);
            log.debug("WebSocket disconnected: userId={}", userId);
        }
    }

    public void sendProgress(Long userId, Long conversionId, int progress, String status) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                var payload = Map.of(
                        "conversionId", conversionId,
                        "progressPercent", progress,
                        "status", status
                );
                session.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
            } catch (Exception e) {
                log.warn("Failed to send WebSocket message to userId={}", userId);
            }
        }
    }

    private Long getUserId(WebSocketSession session) {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        if (query != null) {
            for (String param : query.split("&")) {
                String[] kv = param.split("=");
                if (kv.length == 2 && "userId".equals(kv[0])) {
                    try { return Long.parseLong(kv[1]); } catch (NumberFormatException ignored) {}
                }
            }
        }
        return null;
    }
}
