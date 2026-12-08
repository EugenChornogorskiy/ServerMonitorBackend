package server.monitor.backend.db.products;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.models.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "product", cascade = ALL, orphanRemoval = true)
    private Set<ProductItem> items = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = ALL, orphanRemoval = true)
    private Set<ProductPrivilege> privileges = new HashSet<>();

    private long price;

    public Product(Set<ProductItem> items, long price,Set<ProductPrivilege> privileges,String name) {
        this.price = price;
        this.items = items;
        this.privileges = privileges;
        this.name = name;
    }

    public Product(long price,String name) {
        this.name = name;
        this.price = price;
    }
    public Product(long id, long price,String name) {
        this.name = name;
        this.price = price;
        this.id = id;
    }
    public ProductItem findItem(long id){
        return items.stream().filter(pi -> pi.getItem().getId().equals(id)).findFirst().orElse(null);
    }
    public ProductPrivilege findPrivilege(long id){
        return privileges.stream().filter(pi -> pi.getPrivilege().getId().equals(id)).findFirst().orElse(null);
    }
    public ProductToSend getProductToSend(){
        return new ProductToSend(this.id,
                this.name,
                this.items.stream()
                        .map(i -> new ProductItemToSend(
                                new ItemToSend(i.getItem().getId(),i.getItem().getMaterial(),i.getItem().getDescription(),i.getItem().getItemName()),
                                i.getAmount()))
                        .toList(),
                this.privileges.stream()
                .map(pr -> new ProductPrivilegeToSend(
                        new PrivilegeToSend(pr.getPrivilege().getId(),pr.getPrivilege().getName(),pr.getPrivilege().getDescription(),pr.getPrivilege().getType()),
                        pr.getDurationDays()))
                .toList(),
                this.price
        );
    }
}
