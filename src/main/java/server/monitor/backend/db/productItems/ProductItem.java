package server.monitor.backend.db.productItems;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.models.ProductItemToSend;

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
    public ProductItemToSend getProductItemToSend(){
        return new ProductItemToSend(
                this.item.getItemToSend(),
                this.amount
        );
    }

    public ProductItem(Product product, Item item, int amount) {
        this.product = product;
        this.item = item;
        this.amount = amount;
        this.id = new Key(product.getId(),item.getId());
    }
}
