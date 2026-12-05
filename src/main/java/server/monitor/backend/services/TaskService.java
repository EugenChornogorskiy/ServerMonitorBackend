package server.monitor.backend.services;


import org.springframework.stereotype.Component;
import server.monitor.backend.client.TaskController;
import server.monitor.backend.models.Task;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TaskService {
    private final Map<UUID, Task> tasks = new ConcurrentHashMap<>();
    public void addTask(TaskController.TaskReceived taskRecieved) {
        UUID id = UUID.randomUUID();
        tasks.put(id,new Task(taskRecieved.type(),id,taskRecieved.player_id(),taskRecieved.arguments()));
    }
    public Map<UUID,Task> getTasks() {
        return Map.copyOf(tasks);
    }
    public void clear(UUID id) {
        tasks.remove(id);
    }
}
