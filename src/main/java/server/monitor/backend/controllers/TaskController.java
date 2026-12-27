package server.monitor.backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.models.Task;
import server.monitor.backend.services.TaskService;
import server.monitor.backend.core.handler.exception.TaskValidation;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/task")
public class TaskController {
    public Printer printer;
    public TaskService taskManager;
    public TaskController(Printer printer, TaskService taskManager) {
        this.taskManager = taskManager;
        this.printer = printer;
    }
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/create")
    public ResponseDto<Void> taskReceive(@Valid @RequestBody TaskReceived body) {
        System.out.println("TASKS RECEIVED, players: " + body.toString());
        taskManager.addTask(body);
        printer.printPlayers();
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", null);
    }

    @PatchMapping("/status")
    public ResponseDto<Void> taskStatus(@Valid @RequestBody TaskStatus body) {
        System.out.println("TASKSTATUS RECEIVED, players: " + body.toString());
        if (body.success()) {
            taskManager.clear(body.id);
        }
        else {
            System.out.println("TASK FAILED: " + body.reason());
            taskManager.clear(body.id);
        }
        printer.printPlayers();
        return new ResponseDto<>(
                SuccessCode.RESOURCE_UPDATED, "Successfully updated", null);
    }
    @TaskValidation
    public record TaskReceived(
            @NotNull(message = "Invalid type") Task.Type type,
            @NotNull(message = "Invalid player id") UUID player_id,
            @NotNull(message = "Invalid arguments") Map<String,String> arguments
    ) {}
    public record TaskStatus(@NotNull(message = "Invalid player id") UUID id, boolean success,String reason) {}
}
