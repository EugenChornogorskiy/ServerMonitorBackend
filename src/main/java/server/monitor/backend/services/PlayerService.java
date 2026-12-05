package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.client.PlayerController;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.Player;
import server.monitor.backend.validation.ApiErrors;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    public void authorizePlayer(PlayerController.AuthorizePlayer authorizePlayer) {
        Optional<User> user = userRepository.findByCode(authorizePlayer.code());
        if (user.isPresent()) {
            user.get().setPlayerId(authorizePlayer.id());
            userRepository.save(user.get());
        }
        else{
            throw  new ApiErrors.NotFoundException("Player not found");
        }
    }
}
