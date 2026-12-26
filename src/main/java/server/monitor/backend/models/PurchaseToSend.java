package server.monitor.backend.models;

import server.monitor.backend.db.purchases.Purchase;

import java.time.Instant;

public record PurchaseToSend(long id, ProductToSend product, Purchase.PurchaseStatus status,
                             Instant claimedAt, Instant openedAt, Instant closedAt){
    public PurchaseToSend(Purchase purchase){
        this(
                purchase.getId(),
                new ProductToSend(purchase.getProduct()),
                purchase.getStatus(),
                purchase.getClaimed_at(),
                purchase.getOpened_at(),
                purchase.getClosed_at()
        );
    }
}
