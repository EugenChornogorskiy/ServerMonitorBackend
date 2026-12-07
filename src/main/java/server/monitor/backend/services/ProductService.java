package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import server.monitor.backend.client.ProductController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;
    private final PrivilegeRepository privilegeRepository;
    public ProductService(ProductRepository productRepository,ItemRepository itemRepository,PrivilegeRepository privilegeRepository){
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
        this.privilegeRepository = privilegeRepository;
    }
    public List<Product> getAll(){
        return productRepository.findAll();
    }
    @Transactional
    public void createProduct(ProductController.CreateProduct request){
        Product product = productRepository.save(new Product(request.price()));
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
        if (product.getPrice() != request.price()){
            product.setPrice(request.price());
        }
        productRepository.save(product);
    }
}
