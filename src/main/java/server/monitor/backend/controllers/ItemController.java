package server.monitor.backend.controllers;

import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.models.ProductItemToSend;
import server.monitor.backend.models.ProductPrivilegeToSend;
import server.monitor.backend.services.ItemService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.util.List;
@RestController
@RequestMapping("/item")
public class ItemController {
    public Printer printer;
    private final ItemService itemService;
    public ItemController(Printer printer,ItemService itemService) {
        this.printer = printer;
        this.itemService = itemService;
    }
    @GetMapping("/product/{id}")
    public ResponseDto<List<ProductItemToSend>> getItemByProduct(@PathVariable long id) {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", itemService.getItemsByProduct(id));
    }
    @PostMapping
    public ResponseDto<Void> createItem(@RequestBody CreateItem body) {
        itemService.createItem(body);
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully created", null);
    }
    public record CreateItem(String material, String description, String itemName){}
}
