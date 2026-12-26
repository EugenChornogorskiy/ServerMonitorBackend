package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.ItemController;
import server.monitor.backend.controllers.PrivilegeController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductItemToSend;

import java.util.List;

@Service
public class ItemService {
    private final ProductRepository productRepository;
    private final ProductItemRepository productItemRepository;
    private final ItemRepository itemRepository;
    public ItemService(ProductRepository productRepository, ProductItemRepository productItemRepository,ItemRepository itemRepository){
        this.productRepository = productRepository;
        this.productItemRepository = productItemRepository;
        this.itemRepository = itemRepository;
    }
    public List<ProductItemToSend> getItemsByProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND);
        }
        return productItemRepository.findByProductId(id).stream().map(ProductItemToSend::new).toList();
    }
    @Transactional
    public void createItem(ItemController.CreateItem request){
        Item item = new Item();
        item.setMaterial(request.material());
        item.setDescription(request.description());
        item.setItemName(request.itemName());
        itemRepository.save(item);
    }
}