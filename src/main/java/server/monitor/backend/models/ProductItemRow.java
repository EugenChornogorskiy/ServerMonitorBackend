package server.monitor.backend.models;

public record ProductItemRow(long productId, String productName, ItemToSend item, int amount) {}