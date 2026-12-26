package server.monitor.backend.services;

import org.springframework.stereotype.Service;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductItemToSend;

import java.util.List;

@Service
public class ItemService {
    private final ProductRepository productRepository;
    private final ProductItemRepository productItemRepository;
    public ItemService(ProductRepository productRepository, ProductItemRepository productItemRepository){
        this.productRepository = productRepository;
        this.productItemRepository = productItemRepository;
    }
    public List<ProductItemToSend> getItemsByProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND);
        }
        return productItemRepository.findByProductId(id).stream().map(ProductItemToSend::new).toList();
    }

}