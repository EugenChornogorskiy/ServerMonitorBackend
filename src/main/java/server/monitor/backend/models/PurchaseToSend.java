package server.monitor.backend.models;

import server.monitor.backend.db.purchases.Purchase;

import java.time.Instant;

public record PurchaseToSend(long id, ProductToSend product, Purchase.PurchaseStatus status,
                             Instant claimedAt, Instant openedAt, Instant closedAt){ }
