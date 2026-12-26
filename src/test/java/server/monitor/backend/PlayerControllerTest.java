package server.monitor.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.monitor.backend.controllers.PlayerController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.TaskService;
import server.monitor.backend.socket.PlayersSocketHandler;

import java.util.Optional;
import java.util.UUID;


@WebMvcTest(PlayerController.class)
@Import({Printer.class, TaskService.class, SecurityConfig.class})
class PlayerControllerTest {

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private TaskService taskManager;

    @MockitoBean
    private PlayerService playerService;

    @MockitoBean
    private PlayersSocketHandler playersSocketHandler;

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
    void acceptsPlayers() throws Exception {
        String json = """
                    {
                        "players": {
                          "ebeb55c1-bc68-4a92-8eda-3bedeaa6e676": {
                            "id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e676",
                            "nickname": "Riven1777",
                            "joinTime": "2026-11-06T19:35:19",
                            "position": {"x": 1.38, "y": 76.0, "z": 11.47},
                            "inventory": [{"position": 0, "material": "OAK_LOG", "amount": 1}],
                            "kills": 0,
                            "deaths": 1
                          }
                        }
                    }
                """;

        mvc.perform(post("/player/set")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
    @Test
    void authorizeUnknownPlayer() throws Exception {
        String json = """
                {

                    "id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e676",
                    "code": "1111",
                    "nickname": "Riven"

                }
                """;

        doThrow(new BusinessException(BusinessExceptionReason.USER_NOT_FOUND))
                .when(playerService).authorizePlayer(new PlayerController.AuthorizePlayer(UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e676"),"1111","Riven"));
        mvc.perform(patch("/player/authorize")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }
    @Test
    void authorizePlayerSuccess() throws Exception {

        String json = """
                {
                    "id": "ebeb55c1-bc68-4a92-8eda-3bedeaa6e676",
                    "code": "1111",
                    "nickname": "Riven"
                }
                """;
        when(userRepository.findByCode("1111")).thenReturn(Optional.of(new User(1L, UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e676"),0L,"Riven","email","1111")));
        mvc.perform(patch("/player/authorize")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
}