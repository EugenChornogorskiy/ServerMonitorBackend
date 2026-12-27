package server.monitor.backend.unit;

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
import server.monitor.backend.Printer;
import server.monitor.backend.controllers.TaskController;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import({Printer.class, SecurityConfig.class})
class TaskControllerTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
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

        verify(taskManager).addTask(any());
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

        verify(taskManager).addTask(any());
        taskManager.clear(UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672"));
        verify(taskManager).clear(any());
    }
    @Test
    void acceptsTaskStatus() throws Exception {
        String json = """
        {
          "id": "%s",
          "success": true
        }
        """.formatted("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672");

        mvc.perform(patch("/task/status")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(taskManager).clear(any());
    }
    @Test
    void failureTaskStatus() throws Exception {
        String json = """
        {
          "id": "%s",
          "success": false
        }
        """.formatted("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672");

        mvc.perform(patch("/task/status")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(taskManager).clear(any());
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
    }
    @Test
    void banTaskWithoutArguments() throws Exception {
        String json = """
            {
              "type": "BAN",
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
    }
}