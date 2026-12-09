package server.monitor.backend.db.purchaseLog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "purchase_logs")
@Getter
@NoArgsConstructor
public class PurchaseLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userKeycloakId;
    private Long productId;
    private Instant createdAt;

    public PurchaseLog(String userKeycloakId, Long productId) {
        this.userKeycloakId = userKeycloakId;
        this.productId = productId;
        this.createdAt = Instant.now();
    }
}