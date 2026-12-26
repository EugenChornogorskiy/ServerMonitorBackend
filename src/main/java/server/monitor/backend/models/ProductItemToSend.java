package server.monitor.backend.models;


import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.productItems.ProductItem;

public record ProductItemToSend(ItemToSend item, int amount){
    public ProductItemToSend(ProductItem item){
        this(
                new ItemToSend(item.getItem()),
                item.getAmount()
        );
    }
}

