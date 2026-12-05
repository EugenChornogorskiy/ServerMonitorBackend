package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.services.ProductService;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {
    public Printer printer;
    private final ProductService productService;
    public ProductController(Printer printer,ProductService productService) {
        this.printer = printer;
        this.productService = productService;
    }

    @PostMapping("/create")
    public void createProduct(@Valid @RequestBody CreateProduct body) {
        productService.createProduct(body);
    }
    @DeleteMapping("/delete/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
    public record CreateProduct(List<ProductItem> items, List<ProductPrivilege> privileges, @Positive long price){
    }
    public record ProductItem(long id, @Positive int amount){}
    public record ProductPrivilege(long id, Duration time){}
}
