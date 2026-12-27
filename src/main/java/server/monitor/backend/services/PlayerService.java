package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.controllers.PlayerController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.Player;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@Service
@Transactional
public class PlayerService {
    private final UserRepository userRepository;
    private final Duration TTL;
    private final ObjectMapper mapper;
    private final StringRedisTemplate redis;
    public PlayerService(UserRepository userRepository, @Value("${server-monitor.ttl}") int ttl,
                         StringRedisTemplate redis, ObjectMapper mapper) {
        this.userRepository = userRepository;
        this.TTL = Duration.ofSeconds(ttl);
        this.mapper = mapper;
        this.redis = redis;
    }
    public void convert(PlayerController.SetPlayers body) {
        String json = mapper.writeValueAsString(body.players().values());
        redis.opsForValue().set("players", json, TTL);
    }

    public List<Player> getPlayers() {
        String json = redis.opsForValue().get("players");
        if (json == null) return List.of();
        return List.of(mapper.readValue(json, Player[].class));
    }
    @Transactional
    public void authorizePlayer(PlayerController.AuthorizePlayer authorizePlayer) {
        User user = userRepository.findByCode(authorizePlayer.code()).orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        user.setPlayerId(authorizePlayer.id());
        user.setNickname(authorizePlayer.nickname());
        user.setCode(null);
        userRepository.save(user);
    }
}
