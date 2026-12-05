package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import server.monitor.backend.client.PurchaseController;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.validation.ApiErrors;

import java.time.Instant;

public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CodeGenerator codeGenerator;
    public PurchaseService(PurchaseRepository purchaseRepository, UserRepository userRepository,
                           ProductRepository productRepository,CodeGenerator codeGenerator){
        this.purchaseRepository = purchaseRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.codeGenerator = codeGenerator;
    }
    @Transactional
    public void createPurchase(PurchaseController.CreatePurchase request, String sub){
        User user = userRepository.findByKeycloakId(sub).orElseThrow(() -> new ApiErrors.NotFoundException("User not found"));
        Product product = productRepository.findById(request.productId()).orElseThrow(() -> new ApiErrors.NotFoundException("Product not found"));
        Purchase purchase = new Purchase(user,product, Purchase.PurchaseStatus.OPEN, Instant.now(), codeGenerator.generate());
        purchaseRepository.save(purchase);
    }
}
