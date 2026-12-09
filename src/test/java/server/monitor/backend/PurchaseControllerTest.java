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
import server.monitor.backend.controllers.PurchaseController;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PurchaseController.class)
@Import({PurchaseService.class, ClaimServiceTest.class,SecurityConfig.class})
class PurchaseControllerTest {
    @MockitoBean
    private PurchaseRepository purchaseRepository;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CodeGenerator codeGenerator;

    @MockitoBean
    private PurchaseLogService purchaseLogService;

    @MockitoBean
    private ClaimService claimService;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    @Autowired
    private MockMvc mvc;

    private final User user = new User(1L, null,0L,"Riven","email","1111");
    private final Product product = new Product(1L,100L,"my product");
    private final Purchase purchase = new Purchase(1L,user,product, Purchase.PurchaseStatus.OPEN,null,null,null,"1111");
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

        mvc.perform(patch("/purchase/close")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
    @Test
    void getUserPurchases() throws Exception {
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.of(user));
        when(purchaseRepository.findByUserKeycloakIdWithProduct("kc-123")).thenReturn(List.of(purchase));
        mvc.perform(get("/purchase/user")
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(status().isOk());
    }
    @Test
    void getUnknownUserPurchases() throws Exception {
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.empty());
        mvc.perform(get("/purchase/user")
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(status().isNotFound());
    }
    @Test
    void getAllPurchases() throws Exception {
        when(purchaseRepository.findAllWithProduct()).thenReturn(List.of(purchase));
        mvc.perform(get("/purchase/all")
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(status().isOk());
    }
    @Test
    void createPurchase() throws Exception {
        String json = """
                {
                  "productId": 1
                }
                """;
        Product product = new Product(100L,"my product");
        product.setId(1L);
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        mvc.perform(post("/purchase/create")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isCreated());
    }
    @Test
    void createPurchaseUnknownProduct() throws Exception {
        String json = """
                {
                  "productId": 1
                }
                """;
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        mvc.perform(post("/purchase/create")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }
    @Test
    void createPurchaseUnknownUser() throws Exception {
        String json = """
                {
                  "productId": 1
                }
                """;
        when(userRepository.findByKeycloakId("kc-123")).thenReturn(Optional.empty());
        mvc.perform(post("/purchase/create")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(token -> token.subject("kc-123"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }
}