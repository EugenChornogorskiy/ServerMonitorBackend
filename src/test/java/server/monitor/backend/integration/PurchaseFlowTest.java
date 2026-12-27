package server.monitor.backend.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import server.monitor.backend.controllers.ProductController;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.services.ProductService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PurchaseFlowTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    PurchaseRepository purchaseRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ProductService productService;

    private final UUID playerId = UUID.randomUUID();
    private long productId;

    @BeforeEach
    void prepareData() {
        purchaseRepository.deleteAll();
        productRepository.deleteAll();
        itemRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setKeycloakId("kc-1");
        user.setUsername("Riven");
        user.setPlayerId(playerId);
        userRepository.save(user);

        Item item = itemRepository.save(new Item(null, "DIAMOND_SWORD", "desc", "Sword"));
        productId = productService.createProduct(new ProductController.CreateProduct(
                "Starter kit",
                List.of(new ProductController.ProductItem(item.getId(), 1)),
                List.of(),
                100));
    }

    @Test
    void playerBuysAndReceivesOnlyOnce() throws Exception {
        mvc.perform(post("/purchase/create")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PLAYER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\": " + productId + "}"))
                .andExpect(status().isCreated());

        Purchase purchase = purchaseRepository.findAll().getFirst();
        String code = purchase.getCode();

        mvc.perform(get("/purchase/get")
                        .param("id", playerId.toString())
                        .param("code", code)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].material").value("DIAMOND_SWORD"));

        mvc.perform(patch("/purchase/close")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\": " + purchase.getId() + ", \"status\": \"SUCCESS\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/purchase/get")
                        .param("id", playerId.toString())
                        .param("code", code)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLUGIN"))))
                .andExpect(status().isNotFound());

        Purchase closed = purchaseRepository.findById(purchase.getId()).orElseThrow();
        assertThat(closed.getStatus()).isEqualTo(Purchase.PurchaseStatus.CLOSED);
        assertThat(closed.getCode()).isNull();
    }

}
