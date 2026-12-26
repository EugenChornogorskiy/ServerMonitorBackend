package server.monitor.backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.*;
import server.monitor.backend.models.Player;
import server.monitor.backend.models.Task;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;
import server.monitor.backend.socket.PlayersSocketHandler;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/player")
public class PlayerController {
    private final Printer printer;
    private final TaskService taskManager;
    private final PlayerService playerService;
    private final PlayersSocketHandler playersSocketHandler;

    public PlayerController(Printer printer, TaskService taskManager,
                            server.monitor.backend.services.PlayerService playerService, PlayersSocketHandler playersSocketHandler ) {
        this.taskManager = taskManager;
        this.printer = printer;
        this.playerService = playerService;
        this.playersSocketHandler = playersSocketHandler;

    }
    @PostMapping("/set")
    public ResponseDto<TasksResponse> players(@RequestBody SetPlayers body) {
        System.out.println("SET PLAYERS RECEIVED, players: " + body.players().size());
        playerService.convert(body);
        playersSocketHandler.broadcast();
        printer.printPlayers();
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", new TasksResponse(taskManager.getTasks()));
    }
    @PatchMapping("/authorize")
    public ResponseDto<Void> authorizePlayer(@Valid @RequestBody AuthorizePlayer body) {
        System.out.println("AUTHORIZE PLAYER RECEIVED, players: " + body.toString());
        playerService.authorizePlayer(body);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_UPDATED, "Successfully fetched", null);
    }
    public record SetPlayers(@NotNull Map<UUID, Player> players) {}
    public record AuthorizePlayer(@NotNull UUID id, @NotBlank String code, @NotBlank String nickname) {}
    public record TasksResponse(Map<UUID, Task> tasks) {}
}
