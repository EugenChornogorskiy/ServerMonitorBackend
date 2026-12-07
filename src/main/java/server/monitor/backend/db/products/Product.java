package server.monitor.backend.db.products;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.users.User;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "product", cascade = ALL, orphanRemoval = true)
    private List<ProductItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = ALL, orphanRemoval = true)
    private List<ProductPrivilege> privileges = new ArrayList<>();

    private long price;

    public Product(List<ProductItem> items, long price,List<ProductPrivilege> privileges) {
        this.price = price;
        this.items = items;
        this.privileges = privileges;
    }

    public Product(long price) {
        this.price = price;
    }

    public ProductItem findItem(long id){
        return items.stream().filter(pi -> pi.getItem().getId().equals(id)).findFirst().orElse(null);
    }
    public ProductPrivilege findPrivilege(long id){
        return privileges.stream().filter(pi -> pi.getPrivilege().getId().equals(id)).findFirst().orElse(null);
    }
}
