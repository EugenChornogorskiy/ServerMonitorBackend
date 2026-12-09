package server.monitor.backend.db.items;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.models.ItemToSend;


@Entity
@Table(name = "items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String material;
    private String description;
    private String itemName;

    public ItemToSend getItemToSend(){
        return new ItemToSend(
                this.id,
                this.material,
                this.description,
                this.itemName
        );
    }
}
