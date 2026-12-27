package server.monitor.backend.unit;

import org.junit.jupiter.api.BeforeEach;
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
import server.monitor.backend.controllers.ItemController;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.services.ItemService;
import tools.jackson.databind.ObjectMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(ItemController.class)
@Import({ItemService.class})
public class ItemControllerTest {
    @MockitoBean
    private ProductItemRepository productItemRepository;

    @MockitoBean
    private ItemRepository itemRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private Printer printer;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ItemService itemService;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    private final Item item = new Item(1L,"DIAMOND_SWORD","diamond sword", "diamond sword");
    private final ProductItem productItem = new ProductItem(new ProductItem.Key(1L,1L),null, item, 1);
    private final Product product = new Product();
    @BeforeEach
    void prepare(){
        product.setId(1L);
        Set<ProductItem> items = new HashSet<>();
        items.add(productItem);
        product.setItems(items);
        product.setName("Product");
        productItem.setProduct(product);
    }
    @Test
    void getItemsByProduct() throws Exception {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productItemRepository.findByProductId(1L)).thenReturn(List.of(productItem));

        mvc.perform(get("/item/product/" + 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
    @Test
    void getItemsByUnknownProduct() throws Exception {
        when(productRepository.existsById(2L)).thenReturn(false);

        mvc.perform(get("/item/product/" + 2L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    void createItemSuccess() throws Exception {
        String json = """
            {
              "material": "DIAMOND_SWORD",
              "description": "Diamond sword",
              "itemName": "Sword"
            }
            """;

        mvc.perform(post("/item")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
        verify(itemRepository).save(any(Item.class));
    }
}