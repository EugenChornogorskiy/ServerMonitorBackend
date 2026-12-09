package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.ProductController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productItems.ProductItemRepository;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.models.ProductToSend;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;
    private final PrivilegeRepository privilegeRepository;
    private final ProductItemRepository productItemRepository;
    public ProductService(ProductRepository productRepository, ItemRepository itemRepository, PrivilegeRepository privilegeRepository, ProductItemRepository productItemRepository){
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
        this.privilegeRepository = privilegeRepository;
        this.productItemRepository = productItemRepository;
    }
    public ProductToSend getProductById(long id) {
        return productRepository.findWithDetails(id).orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND)).getProductToSend();
    }
    public List<ProductToSend> getAll(){
        return productRepository.findAllWithDetails().stream()
                .map(Product::getProductToSend)
                .toList();
    }
    @Transactional
    public long createProduct(ProductController.CreateProduct request){
        Product product = productRepository.save(new Product(request.price(),request.name()));
        for (ProductController.ProductItem i : request.items()) {
            Item item = itemRepository.findById(i.id())
                    .orElseThrow(() -> new BusinessException(BusinessExceptionReason.ITEM_NOT_FOUND));
            product.getItems().add(new ProductItem(
                    new ProductItem.Key(product.getId(), item.getId()), product, item, i.amount()));
        }

        for (ProductController.ProductPrivilege p : request.privileges()) {
            Privilege privilege = privilegeRepository.findById(p.id())
                    .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRIVILEGE_NOT_FOUND));
            product.getPrivileges().add(new ProductPrivilege(
                    new ProductPrivilege.Key(product.getId(), privilege.getId()), privilege, product, p.durationDays()));
        }
        return productRepository.save(product).getId();
    }
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));
        productRepository.delete(product);
    }
    @Transactional
    public void updateProduct(ProductController.UpdateProduct request){
        Product product = productRepository.findById(request.id())
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));
        if (!product.getVersion().equals(request.version())) {
            throw new BusinessException(BusinessExceptionReason.VERSION_CONFLICT);
        }
        Set<Long> itemIds = request.items().stream()
                .map(ProductController.ProductItem::id)
                .collect(Collectors.toSet());
        product.getItems().removeIf(pi -> !itemIds.contains(pi.getItem().getId()));

        Set<Long> privilegeIds = request.privileges().stream()
                .map(ProductController.ProductPrivilege::id)
                .collect(Collectors.toSet());
        product.getPrivileges().removeIf(pp -> !privilegeIds.contains(pp.getPrivilege().getId()));
        for (ProductController.ProductItem i : request.items()) {
            ProductItem existing = product.findItem(i.id());
            if (existing != null) {
                existing.setAmount(i.amount());
                continue;
            }

            Item item = itemRepository.findById(i.id())
                    .orElseThrow(() -> new BusinessException(BusinessExceptionReason.ITEM_NOT_FOUND));
            product.getItems().add(new ProductItem(
                    new ProductItem.Key(product.getId(), item.getId()), product, item, i.amount()));
        }

        for (ProductController.ProductPrivilege p : request.privileges()) {
            ProductPrivilege existing = product.findPrivilege(p.id());
            if (existing != null){
                existing.setDurationDays(p.durationDays());
                continue;
            }

            Privilege privilege = privilegeRepository.findById(p.id())
                    .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRIVILEGE_NOT_FOUND));
            product.getPrivileges().add(new ProductPrivilege(
                    new ProductPrivilege.Key(product.getId(), privilege.getId()), privilege, product, p.durationDays()));
        }
        product.setPrice(request.price());
        product.setName(request.name());
        productRepository.save(product);
    }
    @Transactional
    public void addItem(long id, ProductController.AddItem request){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));
        Item item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.ITEM_NOT_FOUND));
        ProductItem productItem = new ProductItem(product,item,request.amount());
        productItemRepository.save(productItem);
    }
}
