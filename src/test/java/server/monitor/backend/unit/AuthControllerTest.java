package server.monitor.backend.unit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.monitor.backend.controllers.AuthController;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.AuthService;
import server.monitor.backend.services.CodeGenerator;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(AuthController.class)
@Import({AuthService.class, SecurityConfig.class})
public class AuthControllerTest {
    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CodeGenerator codeGenerator;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    private final User user = new User(1L, null, 0L, "Riven", "riven@email.com", "1111");

    @Test
    void getMePlayer() throws Exception {
        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(user));

        mvc.perform(get("/auth/me")
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("Riven"))
                .andExpect(jsonPath("$.data.email").value("riven@email.com"))
                .andExpect(jsonPath("$.data.role").value("PLAYER"));
    }

    @Test
    void getMeAdmin() throws Exception {
        when(userRepository.findByKeycloakId("kc-1")).thenReturn(Optional.of(user));

        mvc.perform(get("/auth/me")
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

}
