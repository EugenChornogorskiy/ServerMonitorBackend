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
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.services.ProductService;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductFullCreationTest {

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
    PrivilegeRepository privilegeRepository;

    @Autowired
    PurchaseRepository purchaseRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ProductService productService;

    private final UUID playerId = UUID.randomUUID();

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

    }

    @Test
    void playerBuysAndReceivesOnlyOnce() throws Exception {
        String jsonItem = """
            {
              "material": "DIAMOND_SWORD",
              "description": "Diamond sword",
              "itemName": "Sword"
            }
            """;
        mvc.perform(post("/item")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonItem))
                .andExpect(status().isCreated());

        Item item = itemRepository.findAll().getFirst();

        String jsonPrivilege = """
            {
              "name": "VIP",
              "description": "vip role",
              "type": "VIP"
            }
            """;

        mvc.perform(post("/privilege")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPrivilege))
                .andExpect(status().isCreated());

        Privilege privilege = privilegeRepository.findAll().getFirst();

        String jsonProduct = """
        {
            "items": [{"id": %d, "amount": 1}],
            "privileges": [{"id": %d, "durationDays": 10}],
            "price": 100,
            "name": "Riven"
        }
        """.formatted(item.getId(), privilege.getId());

        mvc.perform(post("/product")
                        .with(csrf())
                        .with(oidcLogin()
                                .idToken(t -> t.subject("kc-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonProduct))
                .andExpect(status().isCreated());


        Product product = productRepository.findAllWithDetails().getFirst();
        assertThat(product.getItems().stream().findFirst().get().getId().itemId()).isEqualTo(item.getId());
        assertThat(product.getPrivileges().stream().findFirst().get().getId().privilegeId()).isEqualTo(privilege.getId());
        assertThat(product.getItems().stream().findFirst().get().getAmount()).isEqualTo(1);
        assertThat(product.getPrivileges().stream().findFirst().get().getDurationDays()).isEqualTo(10);
    }

}
