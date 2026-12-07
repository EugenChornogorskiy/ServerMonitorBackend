package server.monitor.backend;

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
import server.monitor.backend.client.ProductController;
import server.monitor.backend.client.UserController;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.ProductService;
import server.monitor.backend.services.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(UserController.class)
@Import({UserService.class})
public class UserControllerTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    private final User user = new User(1L, null,0L,"Riven","email","1111");

    @Test
    void getAllUsers() throws Exception {
        when(userRepository.findAll()).thenReturn(List.of(user));

        mvc.perform(get("/user/all")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
    @Test
    void getUserProfile() throws Exception {
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.of(user));
        mvc.perform(get("/user/profile")
                .with(oidcLogin()
                        .idToken(token -> token.subject("kc-123"))
                        .authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.username").value(user.getUsername()))
                .andExpect(status().isOk());
    }
    @Test
    void getUnknownUserProfile() throws Exception {
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.empty());
        mvc.perform(get("/user/profile")
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(status().isNotFound());
    }
}