package server.monitor.backend.services;


import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import server.monitor.backend.client.TaskController;
import server.monitor.backend.models.Task;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TaskService {
    private final Map<UUID, Task> tasks = new ConcurrentHashMap<>();
    public void addTask(TaskController.TaskReceived taskReceived) {
        UUID id = UUID.randomUUID();
        tasks.put(id,new Task(taskReceived.type(),id, taskReceived.player_id(), taskReceived.arguments()));
    }
    public Map<UUID,Task> getTasks() {
        return Map.copyOf(tasks);
    }
    public void clear(UUID id) {
        tasks.remove(id);
    }
}
