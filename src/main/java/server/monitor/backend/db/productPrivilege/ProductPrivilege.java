package server.monitor.backend.db.productPrivilege;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.models.PrivilegeToSend;
import server.monitor.backend.models.ProductPrivilegeToSend;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
@Entity
@Table(name = "product_privilege")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductPrivilege {
    @EmbeddedId
    private ProductPrivilege.Key id;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("productId")
    private Product product;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("privilegeId")
    private Privilege privilege;
    private Duration durationDays;
    private String name;

    @Embeddable
    public record Key(Long productId, Long privilegeId) implements Serializable {}

    public ProductPrivilege(ProductPrivilege.Key id, Privilege privilege, Product product, Duration durationDays) {
        this.durationDays = durationDays;
        this.privilege = privilege;
        this.product = product;
        this.id = id;
    }
    public ProductPrivilegeToSend getProductPrivilegeToSend(){
        return new ProductPrivilegeToSend(
                this.privilege.getPrivilegeToSend(),
                this.durationDays
        );
    }

}
