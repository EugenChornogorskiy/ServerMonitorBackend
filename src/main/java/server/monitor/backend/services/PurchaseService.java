package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import server.monitor.backend.client.PurchaseController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.PurchaseToSend;

import java.time.Instant;
import java.util.List;
@Service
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
        User user = userRepository.findByKeycloakId(sub).orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        Product product = productRepository.findById(request.productId()).orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));
        Purchase purchase = new Purchase(user,product, Purchase.PurchaseStatus.OPEN, Instant.now(), codeGenerator.generate());
        user.setMoney_spend(user.getMoney_spend() + product.getPrice());
        purchaseRepository.save(purchase);
    }
    public List<PurchaseToSend> getPurchasesByUser(String sub){
        userRepository.findByKeycloakId(sub).orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        return purchaseRepository.findByUserKeycloakIdWithProduct(sub).stream().map(p ->
                new PurchaseToSend(p.getId(),p.getProduct().getProductToSend(),p.getStatus(),p.getClaimed_at(),p.getOpened_at(),p.getClosed_at())).toList();
    }
    public List<PurchaseToSend> getAll(){
        return purchaseRepository.findAllWithProduct().stream().map(p ->
                new PurchaseToSend(p.getId(),p.getProduct().getProductToSend(),p.getStatus(),p.getClaimed_at(),p.getOpened_at(),p.getClosed_at())).toList();
    }
}
