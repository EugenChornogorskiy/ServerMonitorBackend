package server.monitor.backend.db.productPrivilege;

import jakarta.persistence.*;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.products.Product;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
@Entity
@Table(name = "product_privilege")
public class ProductPrivilege {
    @EmbeddedId
    private ProductPrivilege.Key id;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("productId")
    private Product product;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("privilegeId")
    private Privilege privilege;
    private Duration durationDays;

    @Embeddable
    public record Key(Long productId, Long privilegeId) implements Serializable {}

    public ProductPrivilege(ProductPrivilege.Key id, Privilege privilege, Product product, Duration durationDays) {
        this.durationDays = durationDays;
        this.privilege = privilege;
        this.product = product;
        this.id = id;
    }

    public ProductPrivilege.Key getId() {
        return id;
    }

    public void setId(ProductPrivilege.Key id) {
        this.id = id;
    }

    public Duration getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Duration durationDays) {
        this.durationDays = durationDays;
    }

    public Privilege getPrivilege() {
        return privilege;
    }

    public void setPrivilege(Privilege privilege) {
        this.privilege = privilege;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
