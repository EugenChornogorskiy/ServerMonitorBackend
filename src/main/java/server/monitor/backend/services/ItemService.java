package server.monitor.backend.services;

import org.springframework.stereotype.Service;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductItemRow;
import server.monitor.backend.models.ProductItemToSend;

import java.util.List;

@Service
public class ItemService {
    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;
    private final ProductItemRepository productItemRepository;
    public ItemService(ProductRepository productRepository, ItemRepository itemRepository, ProductItemRepository productItemRepository){
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
        this.productItemRepository = productItemRepository;
    }
    public List<ProductItemToSend> getItemsByProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND);
        }
        return productItemRepository.findByProductId(id).stream().map(ProductItem::getProductItemToSend).toList();
    }
    public List<ProductItemRow> getAllProductItems() {
        return productItemRepository.findAllWithProductAndItem().stream().map(pi ->
                new ProductItemRow(
                        pi.getProduct().getId(),
                        pi.getProduct().getName(),
                        pi.getItem().getItemToSend(),
                        pi.getAmount()
                )
        ).toList();
    }
}
