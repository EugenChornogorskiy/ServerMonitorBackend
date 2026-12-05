package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import server.monitor.backend.client.ProductController;
import server.monitor.backend.client.PurchaseController;
import server.monitor.backend.db.items.Item;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.privileges.Privilege;
import server.monitor.backend.db.privileges.PrivilegeRepository;
import server.monitor.backend.db.productItems.ProductItem;
import server.monitor.backend.db.productPrivilege.ProductPrivilege;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.validation.ApiErrors;


public class ProductService {
    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;
    private final PrivilegeRepository privilegeRepository;
    public ProductService(ProductRepository productRepository,ItemRepository itemRepository,PrivilegeRepository privilegeRepository){
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
        this.privilegeRepository = privilegeRepository;
    }
    @Transactional
    public void createProduct(ProductController.CreateProduct request){
        Product product = productRepository.save(new Product(request.price()));
        for (ProductController.ProductItem i : request.items()) {
            Item item = itemRepository.findById(i.id())
                    .orElseThrow(() -> new ApiErrors.NotFoundException("Item " + i.id() + " not found"));
            product.getItems().add(new ProductItem(
                    new ProductItem.Key(product.getId(), item.getId()), product, item, i.amount()));
        }

        for (ProductController.ProductPrivilege p : request.privileges()) {
            Privilege privilege = privilegeRepository.findById(p.id())
                    .orElseThrow(() -> new ApiErrors.NotFoundException("Privilege " + p.id() + " not found"));
            product.getPrivileges().add(new ProductPrivilege(
                    new ProductPrivilege.Key(product.getId(), privilege.getId()), privilege, product, p.time()));
        }
    }
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ApiErrors.NotFoundException("Product " + id + " not found"));
        productRepository.delete(product);
    }
}
