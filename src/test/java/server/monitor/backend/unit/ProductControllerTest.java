package server.monitor.backend.unit;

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
import server.monitor.backend.controllers.ProductController;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.security.SecurityConfig;
import server.monitor.backend.services.ProductService;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({Printer.class, ProductService.class, SecurityConfig.class})

public class ProductControllerTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private ItemRepository itemRepository;

    @MockitoBean
    private PrivilegeRepository privilegeRepository;

    @MockitoBean
    private Printer printer;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private PurchaseRepository purchaseRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    private final Item item = new Item(1L,"SWORD","sword","diamond sword");
    private final Privilege privilege = new Privilege(1L,"VIP","vip priv","VIP");
    private final Product product = new Product(1L,100L,"my product");

    @Test
    void getAllProducts() throws Exception {
        when(productRepository.findAllWithDetails()).thenReturn(List.of(product));

        mvc.perform(get("/product/all")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
    @Test
    void getProductById() throws Exception {
        when(productRepository.findWithDetails(product.getId())).thenReturn(Optional.of(product));

        mvc.perform(get("/product/" + product.getId())
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
    @Test
    void createProduct() throws Exception {
        Product product = new Product(1L,100L,"my product");
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(privilegeRepository.findById(1L)).thenReturn(Optional.of(privilege));
        String json = """
                {
                    "items": [{"id": "1", "amount":"1"}],
                    "privileges": [{"id": "1", "durationDays":"10"}],
                    "price": "100",
                    "name": "Riven"
                }
                """;
        mvc.perform(post("/product")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/product/1"));
        assertEquals(1,product.getItems().size());
        assertEquals(1,product.getPrivileges().size());
        assertEquals(100,product.getPrice());
        assertEquals(10L,product.findPrivilege(1L).getDurationDays());
    }
    @Test
    void createProductUnknownItem() throws Exception {
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());
        when(privilegeRepository.findById(1L)).thenReturn(Optional.of(privilege));
        String json = """
                {
                    "items": [{"id": "1", "amount":"1"}],
                    "privileges": [{"id": "1", "durationDays":"10"}],
                    "price": "100",
                    "name": "Riven"
                }
                """;
        mvc.perform(post("/product")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound());
    }
    @Test
    void createProductUnknownPrivilege() throws Exception {
        Product product = new Product(100L,"my product");
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(privilegeRepository.findById(1L)).thenReturn(Optional.empty());
        String json = """
                {
                    "items": [{"id": "1", "amount":"1"}],
                    "privileges": [{"id": "1", "durationDays":"10"}],
                    "price": "100",
                    "name": "Riven"
                }
                """;
        mvc.perform(post("/product")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }
    @Test
    void deleteProductUnknownProduct() throws Exception {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        mvc.perform(delete("/product/delete/{id}", 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound());
    }
    @Test
    void deleteProduct() throws Exception {
        Product product = new Product(100L,"my product");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        mvc.perform(delete("/product/delete/{id}", 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(print())
                .andExpect(status().isNoContent());
    }
    @Test
    void updateProduct() throws Exception {
        Product product = new Product(100L,"my product");
        product.setPrivileges(new HashSet<>(Set.of(new ProductPrivilege(new ProductPrivilege.Key(1L,1L),privilege,product,10L))));
        product.setItems(new HashSet<>(Set.of(new ProductItem(new ProductItem.Key(1L,1L),product,item,10))));
        product.setId(1L);

        Item item2 = new Item(2L,"SWORD","sword","diamond sword");
        Privilege privilege2 = new Privilege(2L,"VIP","vip priv","VIP");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(privilegeRepository.findById(1L)).thenReturn(Optional.of(privilege));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(item2));
        when(privilegeRepository.findById(2L)).thenReturn(Optional.of(privilege2));
        String json = """
                {
                    "id": "1",
                    "items": [{"id": "1", "amount":"1"},{"id": "2", "amount":"10"}],
                    "privileges": [{"id": "1", "durationDays":"100"},{"id": "2", "durationDays":"20"}],
                    "price": "1000",
                    "name": "Riven1"
                }
                """;
        mvc.perform(patch("/product/edit")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
        assertEquals(2,product.getItems().size());
        assertEquals(2,product.getPrivileges().size());
        assertEquals(1000,product.getPrice());
        assertEquals(100L,product.findPrivilege(1L).getDurationDays());
        assertEquals(1,product.findItem(1L).getAmount());
    }
}