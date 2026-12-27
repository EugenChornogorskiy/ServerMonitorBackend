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
import server.monitor.backend.controllers.PrivilegeController;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.productPrivilege.ProductPrivilegeRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.services.PrivilegeService;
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

@WebMvcTest(PrivilegeController.class)
@Import({PrivilegeService.class})
public class PrivilegeControllerTest {
    @MockitoBean
    private ProductPrivilegeRepository productPrivilegeRepository;

    @MockitoBean
    private PrivilegeRepository privilegeRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private Printer printer;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PrivilegeService privilegeService;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;

    private final Privilege privilege = new Privilege(1L,"VIP","you will be able to fly", "VIP");
    private final ProductPrivilege productPrivilege = new ProductPrivilege(new ProductPrivilege.Key(1L,1L),privilege, null, 10L);
    private final Product product = new Product();
    @BeforeEach
    void prepare(){
        product.setId(1L);
        Set<ProductPrivilege> privileges = new HashSet<>();
        privileges.add(productPrivilege);
        product.setPrivileges(privileges);
        product.setName("Product");
        productPrivilege.setProduct(product);
    }
    @Test
    void getPrivilegesByProduct() throws Exception {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productPrivilegeRepository.findByProductId(1L)).thenReturn(List.of(productPrivilege));

        mvc.perform(get("/privilege/product/" + 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }
    @Test
    void getItemsByUnknownProduct() throws Exception {
        when(productRepository.existsById(2L)).thenReturn(false);

        mvc.perform(get("/privilege/product/" + 2L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    void createItemSuccess() throws Exception {
        String json = """
            {
              "name": "VIP",
              "description": "vip role",
              "type": "VIP"
            }
            """;

        mvc.perform(post("/privilege")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
        verify(privilegeRepository).save(any(Privilege.class));
    }
}