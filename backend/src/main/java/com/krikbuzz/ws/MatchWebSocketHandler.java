package com.krikbuzz.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.model.Ball;
import com.krikbuzz.model.ChatMessage;
import com.krikbuzz.repo.BallRepository;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private final BallRepository balls;
    private final ObjectMapper mapper = new ObjectMapper();

    private final Map<String, List<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    public MatchWebSocketHandler(BallRepository balls) {
        this.balls = balls;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        Map<String, String> query = query(session.getUri());

        String matchId = query.getOrDefault("matchId", "demo");

        long since = 0;

        try {
            since = Math.max(
                    0,
                    Long.parseLong(query.getOrDefault("since", "0"))
            );
        } catch (NumberFormatException ignored) {
        }

        sessions.computeIfAbsent(
                matchId,
                key -> new CopyOnWriteArrayList<>()
        ).add(session);

        try {
            List<Ball> previousBalls =
                    balls.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                            matchId, since
                    );

            for (Ball ball : previousBalls) {

                if (!session.isOpen()) {
                    break;
                }

                synchronized (session) {

                    if (!session.isOpen()) {
                        break;
                    }

                    session.sendMessage(
                            new TextMessage(
                                    mapper.writeValueAsString(
                                            ballPayload(ball)
                                    )
                            )
                    );
                }
            }

        } catch (IOException e) {

            removeSession(session);

        } catch (Exception e) {

            removeSession(session);
            throw e;
        }

        if (!session.isOpen()) {
            removeSession(session);
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {
        removeSession(session);
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception
    ) {
        removeSession(session);

        try {
            if (session.isOpen()) {
                session.close(CloseStatus.SERVER_ERROR);
            }
        } catch (IOException ignored) {
        }
    }

    private void removeSession(WebSocketSession session) {

        sessions.values().forEach(list -> list.remove(session));

        sessions.entrySet().removeIf(
                entry -> entry.getValue().isEmpty()
        );
    }

    public void broadcast(Ball ball) {

        broadcastToMatch(
                ball.getMatchId(),
                ballPayload(ball)
        );
    }

    public void broadcastChat(ChatMessage chat) {

        Map<String, Object> event = new LinkedHashMap<>();

        event.put("type", "chat");
        event.put("matchId", chat.getMatchId());
        event.put("id", chat.getId());
        event.put("userName", chat.getUserName());
        event.put("message", chat.getMessage());
        event.put("createdAt", chat.getCreatedAt());

        broadcastToMatch(chat.getMatchId(), event);
    }

    private void broadcastToMatch(
            String matchId,
            Map<String, Object> payload
    ) {

        String json;

        try {
            json = mapper.writeValueAsString(payload);
        } catch (Exception e) {
            return;
        }

        List<WebSocketSession> matchSessions =
                sessions.getOrDefault(matchId, List.of());

        for (WebSocketSession session : matchSessions) {

            try {

                synchronized (session) {

                    if (session.isOpen()) {
                        session.sendMessage(
                                new TextMessage(json)
                        );
                    }
                }

            } catch (Exception e) {

                removeSession(session);
            }
        }
    }

    private Map<String, Object> ballPayload(Ball ball) {

        Map<String, Object> map = new LinkedHashMap<>();

        map.put("type", "ball");
        map.put("matchId", ball.getMatchId());
        map.put("seq", ball.getSeq());
        map.put("over", ball.getOverNumber());
        map.put("ball", ball.getBallNumber());
        map.put("runs", ball.getRuns());
        map.put("wicket", ball.isWicket());
        map.put("commentary", ball.getCommentary());

        return map;
    }

    private Map<String, String> query(URI uri) {

        Map<String, String> result = new HashMap<>();

        if (uri == null || uri.getRawQuery() == null) {
            return result;
        }

        for (String pair : uri.getRawQuery().split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                result.put(
                        URLDecoder.decode(
                                parts[0],
                                StandardCharsets.UTF_8
                        ),
                        URLDecoder.decode(
                                parts[1],
                                StandardCharsets.UTF_8
                        )
                );
            }
        }

        return result;
    }
}
