package server.monitor.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.monitor.backend.controllers.TaskController;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.models.Task;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import({Printer.class, TaskService.class, SecurityConfig.class})
class TaskControllerTest {

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private TaskService taskManager;

    @MockitoBean
    private PlayerService players;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    @BeforeEach
    void resetTasks() {
        taskManager.getTasks().keySet().forEach(taskManager::clear);
    }

    @Test
    void acceptsTasks() throws Exception {
        String json = """
            {
              "type": "KICK",
              "player_id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e672",
              "arguments": {}
            }
            """;

        mvc.perform(post("/task/create")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, taskManager.getTasks().size());
        Task saved = taskManager.getTasks().values().iterator().next();
        assertAll(
                () -> assertEquals(Task.Type.KICK, saved.type()),
                () -> assertEquals(UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672"), saved.player_id()),
                () -> assertTrue(saved.arguments().isEmpty())
        );
    }
    @Test
    void clearRemovesTask() throws Exception {
        String json = """
            {
              "type": "KICK",
              "player_id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e672",
              "arguments": {}
            }
            """;

        mvc.perform(post("/task/create")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertEquals(1, taskManager.getTasks().size());
        Task saved = taskManager.getTasks().values().iterator().next();
        taskManager.clear(saved.id());
        assertEquals(0, taskManager.getTasks().size());
    }
    @Test
    void acceptsTaskStatus() throws Exception {
        taskManager.addTask(new TaskController.TaskReceived(Task.Type.KICK,UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672"),Map.of()));
        Task saved = taskManager.getTasks().values().iterator().next();

        String json = """
        {
          "id": "%s",
          "success": true
        }
        """.formatted(saved.id());

        mvc.perform(patch("/task/status")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        assertEquals(0, taskManager.getTasks().size());
    }
    @Test
    void giveTaskWithoutArguments() throws Exception {
        String json = """
            {
              "type": "GIVE",
              "player_id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e672",
              "arguments": {}
            }
            """;

        mvc.perform(post("/task/create")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("arguments")))
        ;

        assertEquals(0, taskManager.getTasks().size());
    }
}