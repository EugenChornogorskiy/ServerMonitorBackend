package server.monitor.backend.db.purchases;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.repository.query.Param;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.users.User;
import server.monitor.backend.models.PurchaseToSend;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Enumerated(EnumType.STRING)
    private PurchaseStatus status;

    private Instant claimed_at;
    private Instant opened_at;
    private Instant closed_at;
    @Column(nullable = false, unique = true, length = 8)
    private String code;

    public Purchase(User user, Product product, PurchaseStatus status, Instant opened_at, String code) {
        this.user = user;
        this.product = product;
        this.status = status;
        this.opened_at = opened_at;
        this.code = code;
    }

    public enum PurchaseStatus {
        OPEN,
        CLOSED,
        CLAIMED
    }
    public PurchaseToSend getPurchaseToSend(){
        return new PurchaseToSend(
                this.id,
                this.product.getProductToSend(),
                this.status,
                this.claimed_at,
                this.opened_at,
                this.closed_at
        );
    }
}
