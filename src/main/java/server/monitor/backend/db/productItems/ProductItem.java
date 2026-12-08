package server.monitor.backend.db.productItems;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.products.Product;

import java.io.Serializable;
@Entity
@Table(name = "product_item")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductItem {
    @EmbeddedId
    private Key id;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("productId") private Product product;
    @ManyToOne(fetch = FetchType.LAZY) @MapsId("itemId")    private Item item;
    private int amount;

    @Embeddable
    public record Key(Long productId, Long itemId) implements Serializable {}
}
