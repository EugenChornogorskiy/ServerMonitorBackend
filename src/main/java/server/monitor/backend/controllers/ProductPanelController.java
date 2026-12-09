package server.monitor.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.db.items.ItemRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.models.ProductForm;
import server.monitor.backend.services.ItemService;
import server.monitor.backend.services.ProductFileService;
import server.monitor.backend.services.ProductService;
import server.monitor.backend.services.PurchaseService;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/panel")
public class ProductPanelController {
    private final ProductService productService;
    private final ProductFileService productFileService;
    private final ItemService itemService;
    private final ItemRepository itemRepository;
    private final PurchaseService purchaseService;

    public ProductPanelController(ProductService productService, ProductFileService productFileService,
                                  ItemService itemService, ItemRepository itemRepository, PurchaseService purchaseService) {
        this.productService = productService;
        this.productFileService = productFileService;
        this.itemService = itemService;
        this.itemRepository = itemRepository;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/products")
    public String list(Model model) {
        model.addAttribute("products", productService.getAll());
        return "products/list";
    }

    @GetMapping("/products/new")
    public String form(Model model) {
        model.addAttribute("form", new ProductForm());
        return "products/form";
    }

    @PostMapping("/products")
    public String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "products/form";
        }
        productService.createProduct(new ProductController.CreateProduct(
                form.getName(), List.of(), List.of(), form.getPrice()));
        return "redirect:/panel/products";
    }
    @GetMapping("/products/{id}")
    public String details(@PathVariable long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("files", productFileService.list(id));
        model.addAttribute("allItems", itemRepository.findAll());
        return "products/details";
    }

    @PostMapping("/products/{id}/items")
    public String addItem(@PathVariable long id, @RequestParam long itemId, @RequestParam int amount, RedirectAttributes ra) {
        if (amount <= 0) {
            ra.addFlashAttribute("error", "Amount must be positive");
            return "redirect:/panel/products/" + id;
        }
        try {
            productService.addItem(id, new ProductController.AddItem(itemId, amount));
            ra.addFlashAttribute("success", "Item added");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/panel/products/" + id;
    }

    @PostMapping("/products/{id}/files")
    public String uploadFile(@PathVariable long id, @RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        try {
            productFileService.upload(id, file);
            ra.addFlashAttribute("success", "File uploaded");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Could not read the file");
        }
        return "redirect:/panel/products/" + id;
    }

    @GetMapping("/products/items")
    public String allItems(Model model) {
        model.addAttribute("rows", itemService.getAllProductItems());
        return "items/list";
    }
    @GetMapping("/purchases")
    public String list(@RequestParam(defaultValue = "OPEN") Purchase.PurchaseStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @AuthenticationPrincipal OidcUser user,
                       Model model) {
        model.addAttribute("result", purchaseService.getPurchasesByStatus(status, page, size));
        model.addAttribute("status", status);
        model.addAttribute("statuses", Purchase.PurchaseStatus.values());
        model.addAttribute("products", productService.getAll());
        model.addAttribute("loggedIn", user != null);
        return "purchases/list";
    }

    @PostMapping("/purchases")
    public String create(@RequestParam long productId, @AuthenticationPrincipal OidcUser user, RedirectAttributes ra) {
        if (user == null) {
            ra.addFlashAttribute("error", "Log in first");
            return "redirect:/panel/purchases";
        }
        try {
            purchaseService.createPurchase(new PurchaseController.CreatePurchase(productId), user.getSubject());
            ra.addFlashAttribute("success", "Purchase created");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/panel/purchases?status=OPEN";
    }
}