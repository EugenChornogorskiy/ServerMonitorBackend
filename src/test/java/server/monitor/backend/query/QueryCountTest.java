package server.monitor.backend.query;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.ProductToSend;
import server.monitor.backend.security.KeycloakOidcUserService;
import server.monitor.backend.services.ProductService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Testcontainers
@Import(ProductService.class)
public class QueryCountTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private TestEntityManager em;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private PrivilegeRepository privilegeRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private ProductService productService;

    @MockitoBean
    ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    KeycloakOidcUserService keycloakOidcUserService;
    private Statistics statistics;
    private void startCounting() {
        em.flush();
        em.clear();
        statistics.clear();
    }
    @BeforeEach
    void setUp() {
        em.clear();
        statistics = em.getEntityManager().getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.clear();
    }
    @Test
    void getProductByIdIsOneStatement() {
        Product product = new Product();
        productRepository.save(product);
        startCounting();
        ProductToSend productToSend = productService.getProductById(product.getId());

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
    @Test
    void getAllIsOneStatement() {
        Product product = new Product();
        productRepository.save(product);
        startCounting();
        List<ProductToSend> products = productService.getAll();
        assertThat(products).extracting(ProductToSend::id).containsOnly(product.getId());
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
}
