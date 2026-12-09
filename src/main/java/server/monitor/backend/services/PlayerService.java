package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.controllers.PlayerController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.Player;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PlayerService {
    private final UserRepository userRepository;
    private final Duration TTL;
    private List<Player> players =new ArrayList<>();
    private volatile Instant lastUpdate = Instant.EPOCH;
    private boolean isAlive() {
        return Duration.between(lastUpdate, Instant.now()).compareTo(TTL) < 0;
    }
    public PlayerService(UserRepository userRepository, @Value("${server-monitor.ttl}") int ttl) {
        this.userRepository = userRepository;
        this.TTL = Duration.ofSeconds(ttl);
    }
    public List<Player> getPlayers() {
        return isAlive() ?  List.copyOf(players) : List.of();
    }

    public void convert(PlayerController.SetPlayers body) {
        players = List.copyOf(body.players().values());
        lastUpdate = Instant.now();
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
