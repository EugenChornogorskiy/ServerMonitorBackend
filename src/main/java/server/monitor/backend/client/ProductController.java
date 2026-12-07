package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.services.ClaimService;
import server.monitor.backend.services.ProductService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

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
    @GetMapping("/all")
    public ResponseDto<List<Product>> getAllProducts() {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", productService.getAll());
    }
    @PostMapping("/create")
    public ResponseDto<Void> createProduct(@Valid @RequestBody CreateProduct body) {
        productService.createProduct(body);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", null);
    }
    @PatchMapping("/edit")
    public ResponseDto<Void> updateProduct(@Valid @RequestBody UpdateProduct body) {
        productService.updateProduct(body);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully updated", null);
    }
    @DeleteMapping("/delete/{id}")
    public ResponseDto<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_DELETED, "Successfully deleted", null);
    }
    public record CreateProduct(List<ProductItem> items, List<ProductPrivilege> privileges, @Positive long price){
    }
    public record UpdateProduct(long id,List<ProductItem> items, List<ProductPrivilege> privileges, @Positive long price){
    }
    public record ProductItem(long id, @Positive int amount){}
    public record ProductPrivilege(long id, Duration durationDays){}
}
