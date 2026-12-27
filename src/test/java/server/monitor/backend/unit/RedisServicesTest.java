package server.monitor.backend.unit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import server.monitor.backend.controllers.PlayerController;
import server.monitor.backend.controllers.TaskController;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.Player;
import server.monitor.backend.models.Task;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.mock;

@Testcontainers
class RedisServicesTest {

    @Container
    static GenericContainer<?> container = new GenericContainer<>("redis:7").withExposedPorts(6379);

    static LettuceConnectionFactory connection;
    static StringRedisTemplate redis;

    private final ObjectMapper mapper = JsonMapper.builder().build();
    private final UUID playerId = UUID.randomUUID();

    @BeforeAll
    static void connect() {
        connection = new LettuceConnectionFactory(container.getHost(), container.getMappedPort(6379));
        connection.afterPropertiesSet();
        connection.start();
        redis = new StringRedisTemplate(connection);
    }

    @AfterAll
    static void disconnect() {
        connection.destroy();
    }

    @BeforeEach
    void clean() {
        redis.delete(List.of("tasks", "players"));
    }


    @Test
    void taskSurvivesBackendRestart() {
        new TaskService(redis, mapper).addTask(kick());

        Map<UUID, Task> tasks = new TaskService(redis, mapper).getTasks();

        assertThat(tasks).hasSize(1);
        Task task = tasks.values().iterator().next();
        assertThat(task.type()).isEqualTo(Task.Type.KICK);
        assertThat(task.player_id()).isEqualTo(playerId);
    }

    @Test
    void clearRemovesOnlyOneTask() {
        TaskService service = new TaskService(redis, mapper);
        service.addTask(kick());
        service.addTask(kick());
        UUID first = service.getTasks().keySet().iterator().next();

        service.clear(first);

        assertThat(service.getTasks()).hasSize(1).doesNotContainKey(first);
    }


    @Test
    void playersAreSavedAndRead() {
        PlayerService service = playerService(30);
        Player player = player();

        service.convert(new PlayerController.SetPlayers(Map.of(playerId, player)));

        assertThat(service.getPlayers()).containsExactly(player);
    }

    @Test
    void playersDisappearAfterTtl() throws Exception {
        PlayerService service = playerService(1);
        service.convert(new PlayerController.SetPlayers(Map.of(playerId, player())));

        Thread.sleep(1500);

        assertThat(service.getPlayers()).isEmpty();
    }


    private TaskController.TaskReceived kick() {
        return new TaskController.TaskReceived(Task.Type.KICK, playerId, Map.of());
    }

    private PlayerService playerService(int ttl) {
        return new PlayerService(mock(UserRepository.class), ttl, redis, mapper);
    }

    private Player player() {
        return new Player(playerId, "Riven", LocalDateTime.of(2026, 12, 27, 18, 0),
                new Player.Position(1, 64, 1),
                List.of(new Player.PlayerItem(0, "DIAMOND_SWORD", 1)), 0, 0);
    }
}
