package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.controllers.PurchaseController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.products.ProductRepository;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.models.PageResponse;
import server.monitor.backend.models.PurchaseToSend;

import java.time.Instant;
import java.util.List;
@Service
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CodeGenerator codeGenerator;
    private final PurchaseLogService purchaseLogService;
    private final int MAX_PAGE_SIZE;
    public PurchaseService(PurchaseRepository purchaseRepository, UserRepository userRepository, ProductRepository productRepository,
                           CodeGenerator codeGenerator, PurchaseLogService purchaseLogService, @Value("${pages.max-page-size}") int maxPageSize){
        this.purchaseRepository = purchaseRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.codeGenerator = codeGenerator;
        this.purchaseLogService = purchaseLogService;
        this.MAX_PAGE_SIZE = maxPageSize;
    }
    @Transactional
    public void createPurchase(PurchaseController.CreatePurchase request, String sub){
        purchaseLogService.logAttempt(sub, request.productId());
        User user = userRepository.findByKeycloakId(sub).orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        Product product = productRepository.findById(request.productId()).orElseThrow(() -> new BusinessException(BusinessExceptionReason.PRODUCT_NOT_FOUND));
        Purchase purchase = new Purchase(user,product, Purchase.PurchaseStatus.OPEN, Instant.now(), codeGenerator.generate());
        user.setMoney_spend(user.getMoney_spend() + product.getPrice());
        purchaseRepository.save(purchase);
    }
    public List<PurchaseToSend> getPurchasesByUser(String sub){
        userRepository.findByKeycloakId(sub).orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        return purchaseRepository.findByUserKeycloakIdWithProduct(sub).stream().map(Purchase::getPurchaseToSend).toList();
    }
    public List<PurchaseToSend> getAll(){
        return purchaseRepository.findAllWithProduct().stream().map(Purchase::getPurchaseToSend).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PurchaseToSend> getPurchasesByStatus(Purchase.PurchaseStatus status, int page, int size) {
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id"));

        Page<Purchase> result = purchaseRepository.findByStatusPages(status, pageable);

        return new PageResponse<>(
                result.getContent().stream().map(Purchase::getPurchaseToSend).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }
}
