package server.monitor.backend.socket;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import server.monitor.backend.services.PlayerService;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PlayersSocketHandler extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;
    private final PlayerService playerService;

    public PlayersSocketHandler(ObjectMapper mapper, PlayerService playerService) {
        this.mapper = mapper;
        this.playerService = playerService;
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 5000, 512 * 1024);
        sessions.put(session.getId(), safe);
        send(safe, toJson());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, @NonNull CloseStatus status) {
        sessions.remove(session.getId());
    }

    public void broadcast() {
        String json = toJson();
        sessions.values().forEach(s -> send(s, json));
    }

    private String toJson() {
        return mapper.writeValueAsString(playerService.getPlayers());
    }

    private void send(WebSocketSession session, String json) {
        try {
            session.sendMessage(new TextMessage(json));
        } catch (Exception e) {
            sessions.remove(session.getId());
        }
    }
}
