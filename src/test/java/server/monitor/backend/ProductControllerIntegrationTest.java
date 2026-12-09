package server.monitor.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class ProductControllerIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;
    @MockitoBean
    JwtDecoder jwtDecoder;

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private Product product;
    private Item sword;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE product_item, products, items RESTART IDENTITY CASCADE");
        product = productRepository.save(new Product(100L, "Starter pack"));
        sword = itemRepository.save(new Item(null, "DIAMOND_SWORD", "Sharp sword", "Diamond sword"));
    }

    @Test
    void getProductByIdReturnsDto() throws Exception {
        mvc.perform(get("/product/{id}", product.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(product.getId()))
                .andExpect(jsonPath("$.data.name").value("Starter pack"))
                .andExpect(jsonPath("$.data.price").value(100))
                .andExpect(jsonPath("$.data.version").value(0));
    }

    @Test
    void getUnknownProductReturns404() throws Exception {
        mvc.perform(get("/product/{id}", 999).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void addItemToProduct() throws Exception {
        addItem(product.getId(), sword.getId(), 3)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        Integer amount = jdbcTemplate.queryForObject(
                "select amount from product_item where product_id = ? and item_id = ?",
                Integer.class, product.getId(), sword.getId());
        assertThat(amount).isEqualTo(3);
    }

    @Test
    void addItemToUnknownProductReturns404() throws Exception {
        addItem(999, sword.getId(), 3)
                .andExpect(status().isNotFound());

        long count = jdbcTemplate.queryForObject("select count(*) from product_item", Long.class);
        assertThat(count).isZero();
    }

    @Test
    void addUnknownItemReturns404() throws Exception {
        addItem(product.getId(), 999, 3)
                .andExpect(status().isNotFound());

        long count = jdbcTemplate.queryForObject("select count(*) from product_item", Long.class);
        assertThat(count).isZero();
    }

    @Test
    void addItemWithNonPositiveAmountReturns400() throws Exception {
        addItem(product.getId(), sword.getId(), 0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("amount"));
        long count = jdbcTemplate.queryForObject("select count(*) from product_item", Long.class);
        assertThat(count).isZero();
    }

    private ResultActions addItem(long productId, long itemId, int amount) throws Exception {
        String json = """
                {"itemId": %d, "amount": %d}
                """.formatted(itemId, amount);
        return mvc.perform(post("/product/item/add/{id}", productId)
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}