package server.monitor.backend.models;

import server.monitor.backend.db.products.Product;

import java.util.List;

public record ProductToSend(long id, String name, List<ProductItemToSend> items, List<ProductPrivilegeToSend> privileges, long price){
    public ProductToSend(Product product){
        this(
            product.getId(),
            product.getName(),
            product.getItems().stream()
                    .map(ProductItemToSend::new)
                    .toList(),
            product.getPrivileges().stream()
                    .map(ProductPrivilegeToSend::new)
                    .toList(),
            product.getPrice()
        );
    }
}

