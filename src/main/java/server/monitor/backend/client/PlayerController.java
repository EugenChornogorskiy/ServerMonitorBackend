package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.*;
import server.monitor.backend.models.Player;
import server.monitor.backend.models.Task;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/player")
public class PlayerController {
    private final Printer printer;
    private final TaskService taskManager;
    private final PlayerService playerService;

    public PlayerController(Printer printer, TaskService taskManager, server.monitor.backend.services.PlayerService playerService ) {
        this.taskManager = taskManager;
        this.printer = printer;
        this.playerService = playerService;
    }

    @PostMapping("/set")
    public TasksResponse players(@RequestBody SetPlayers body) {
        System.out.println("SET PLAYERS RECEIVED, players: " + body.players().size());
        playerService.convert(body);
        printer.printPlayers();
        return new TasksResponse(taskManager.getTasks());
    }
    @PostMapping("/authorize")
    public void authorizePlayer(@Valid @RequestBody AuthorizePlayer body) {
        System.out.println("AUTHORIZE PLAYER RECEIVED, players: " + body.toString());
        playerService.authorizePlayer(body);
    }
    public record SetPlayers(@NotNull Map<UUID, Player> players) {}
    public record AuthorizePlayer(@NotNull UUID id, @NotBlank String code) {}
    public record TasksResponse(Map<UUID, Task> tasks) {}
}
