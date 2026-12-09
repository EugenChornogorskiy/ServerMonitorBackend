package server.monitor.backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.models.ProductToSend;
import server.monitor.backend.services.ProductService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.net.URI;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {
    public Printer printer;
    private final ProductService productService;
    public ProductController(Printer printer, ProductService productService) {
        this.printer = printer;
        this.productService = productService;
    }
    @GetMapping("/all")
    public ResponseDto<List<ProductToSend>> getAllProducts() {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", productService.getAll());
    }
    @GetMapping("/{id}")
    public ResponseDto<ProductToSend> getProductById(@PathVariable long id) {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", productService.getProductById(id));
    }
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/create")
    public ResponseEntity<ResponseDto<Void>> createProduct(@Valid @RequestBody CreateProduct body) {
        long id = productService.createProduct(body);
        return ResponseEntity.created(URI.create("/api/product/create/" + id))
                .body(new ResponseDto<>(SuccessCode.RESOURCE_CREATED, "Successfully created", null));
    }
    @PatchMapping("/edit")
    public ResponseDto<Void> updateProduct(@Valid @RequestBody UpdateProduct body) {
        productService.updateProduct(body);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully updated", null);
    }
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/delete/{id}")
    public ResponseDto<Void> deleteProduct(@PathVariable long id) {
        productService.deleteProduct(id);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_DELETED, "Successfully deleted", null);
    }
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/item/add/{id}")
    public ResponseEntity<ResponseDto<Void>> createProduct(@PathVariable long id, @Valid @RequestBody AddItem body) {
        productService.addItem(id,body);
        return ResponseEntity.created(URI.create("/api/item/add/" + id))
                .body(new ResponseDto<>(SuccessCode.RESOURCE_CREATED, "Successfully created", null));
    }
    public record AddItem(long itemId, @Positive int amount) {}
    public record CreateProduct(@NotNull @Size(min = 3, max = 30) String name,
                                List<ProductItem> items,
                                List<ProductPrivilege> privileges,
                                @Min(value = 10) @Max(value = 10000) long price
    ){}
    public record UpdateProduct(long id,
                                @NotNull @Size(min = 3, max = 30) String name,
                                List<ProductItem> items,
                                List<ProductPrivilege> privileges,
                                @Min(value = 10) @Max(value = 10000) long price,
                                @NotNull Long version){
    }
    public record ProductItem(long id, @Positive(message = "Amount must be positive") int amount){}
    public record ProductPrivilege(long id, Duration durationDays){}
}
