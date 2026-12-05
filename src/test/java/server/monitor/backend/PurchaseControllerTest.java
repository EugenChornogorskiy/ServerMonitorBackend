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
import server.monitor.backend.client.PurchaseController;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.ClaimService;
import server.monitor.backend.services.PlayerService;
import server.monitor.backend.services.PurchaseService;
import server.monitor.backend.services.TaskService;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PurchaseController.class)
@Import({Printer.class, TaskService.class, SecurityConfig.class})
class PurchaseControllerTest {
    @MockitoBean
    private PurchaseRepository purchaseRepository;

    @MockitoBean
    private PlayerService players;

    @MockitoBean
    private ClaimService claimService;

    @MockitoBean
    private PurchaseService purchaseService;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    @Autowired
    private MockMvc mvc;

    @Test
    void getPurchase() throws Exception {
        UUID id = UUID.fromString("ebeb55c1-bc68-4a92-8eda-3bedeaa6e672");


        mvc.perform(get("/purchase/get")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .param("id", id.toString())
                        .param("code", "1111"))
                .andExpect(status().isOk());
    }
    @Test
    void closePurchase() throws Exception {
        String json = """
                {
                  "id": 1,
                  "status": "SUCCESS"
                }
                """;

        mvc.perform(post("/purchase/close")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
}