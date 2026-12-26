package server.monitor.backend.models;

import server.monitor.backend.db.items.Item;

public record ItemToSend(long id, String material, String description, String itemName){
    public ItemToSend(Item item){
        this(
                item.getId(),
                item.getMaterial(),
                item.getDescription(),
                item.getItemName()
        );
    }
}

