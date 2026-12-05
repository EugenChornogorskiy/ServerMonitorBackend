package server.monitor.backend;

import org.springframework.stereotype.Component;
import server.monitor.backend.models.Player;
import server.monitor.backend.services.PlayerService;

@Component
public class Printer {
    private final PlayerService players;
    public Printer(PlayerService players){
        this.players = players;
    }
    public void printPlayers() {
        for (Player player : players.getPlayers()) {
            System.out.println(player.toString());
        }
    }
}
