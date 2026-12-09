package server.monitor.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ItemControllerTest {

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

    private Item sword;
    private Item bread;

    @BeforeEach
    void setUp() {
        sword = itemRepository.save(new Item(null, "DIAMOND_SWORD", "Sharp sword", "Diamond sword"));
        bread = itemRepository.save(new Item(null, "BREAD", "Food", "Bread"));
    }

    private Product productWith(String name, Item... items) {
        Product product = productRepository.save(new Product(100L, name));
        for (Item item : items) {
            product.getItems().add(new ProductItem(product, item, 5));
        }
        return productRepository.save(product);
    }

    @Test
    void returnsItemsOfOneProduct() throws Exception {
        Product starter = productWith("Starter pack", sword, bread);
        productWith("Other pack", sword);

        mvc.perform(get("/item/product/{id}", starter.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].item.material", containsInAnyOrder("DIAMOND_SWORD", "BREAD")))
                .andExpect(jsonPath("$.data[0].amount").value(5));
    }

    @Test
    void unknownProductReturns404() throws Exception {
        mvc.perform(get("/item/product/{id}", 999).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void allItemsShowProductNameWithoutNPlusOne() throws Exception {
        productWith("Starter pack", sword, bread);
        productWith("VIP pack", sword);
        productWith("Mega pack", sword, bread);
        productWith("Food pack", bread);


        mvc.perform(get("/item/product/all").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(6)))
                .andExpect(jsonPath("$.data[*].productName",
                        containsInAnyOrder("Starter pack", "Starter pack", "VIP pack",
                                "Mega pack", "Mega pack", "Food pack")));
    }
}
