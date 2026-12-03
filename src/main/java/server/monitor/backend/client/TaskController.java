package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import server.monitor.backend.Printer;
import server.monitor.backend.task.Task;
import server.monitor.backend.task.TaskManager;
import server.monitor.backend.validation.TaskValidation;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/task")
public class TaskController {
    public Printer printer;
    public TaskManager taskManager;
    public TaskController(Printer printer, TaskManager taskManager) {
        this.taskManager = taskManager;
        this.printer = printer;
    }
    @PostMapping("/set")
    public void taskReceive(@Valid@RequestBody TaskReceived body) {
        System.out.println("TASKS RECEIVED, players: " + body.toString());
        taskManager.addTask(body);
        printer.printPlayers();
    }

    @PostMapping("/status")
    public void taskStatus(@Valid @RequestBody TaskStatus body) {
        System.out.println("TASKSTATUS RECEIVED, players: " + body.toString());
        if (body.success()) {
            taskManager.clear(body.id);
        }
        printer.printPlayers();
    }
    @TaskValidation
    public record TaskReceived(@NotNull Task.Type type, @NotNull UUID player_id, Map<String,String> arguments) {
    }
    public record TaskStatus(@NotNull UUID id, @NotNull boolean success) {}
}
