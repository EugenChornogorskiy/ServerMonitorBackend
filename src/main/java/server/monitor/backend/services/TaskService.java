package server.monitor.backend.services;


import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.TaskController;
import server.monitor.backend.models.Task;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class TaskService {
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public TaskService(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public void addTask(TaskController.TaskReceived t) {
        UUID id = UUID.randomUUID();
        Task task = new Task(t.type(), id, t.player_id(), t.arguments());
        redis.opsForHash().put("tasks", id.toString(), mapper.writeValueAsString(task));
    }

    public Map<UUID, Task> getTasks() {
        HashOperations<String, String, String> hash = redis.opsForHash();
        Map<UUID, Task> result = new HashMap<>();
        hash.entries("tasks").forEach((id, json) ->
                result.put(UUID.fromString(id), mapper.readValue(json, Task.class)));
        return result;
    }

    public void clear(UUID id) {
        redis.opsForHash().delete("tasks", id.toString());
    }
}
