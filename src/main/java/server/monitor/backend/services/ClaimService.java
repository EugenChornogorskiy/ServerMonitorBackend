package server.monitor.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.controllers.PurchaseController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.purchases.PurchaseRepository;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ClaimService {
    private final UserRepository userRepository;
    private final PurchaseRepository purchaseRepository;
    private final long claimTimeoutMinutes;
    public ClaimService(UserRepository userRepository, PurchaseRepository purchaseRepository, @Value("${claim.timeout-minutes:5}") long claimTimeoutMinutes) {
        this.userRepository = userRepository;
        this.purchaseRepository = purchaseRepository;
        this.claimTimeoutMinutes = claimTimeoutMinutes;
    }
    public ClaimResponse claim(ClaimRequest claimRequest) {
        User user = userRepository.findByPlayerId(claimRequest.player_uuid())
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PLAYER_NOT_LINKED));
        Purchase purchase = purchaseRepository.findByUserIdAndCode(user.getId(),claimRequest.code())
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PURCHASE_NOT_FOUND));

        if (purchase.getStatus() == Purchase.PurchaseStatus.CLOSED) {
            throw new BusinessException(BusinessExceptionReason.PURCHASE_ALREADY_CLAIMED);
        }

        if (purchase.getStatus() == Purchase.PurchaseStatus.CLAIMED && purchase.getClaimed_at() != null) {
            Instant deadline = purchase.getClaimed_at().plus(Duration.ofMinutes(claimTimeoutMinutes));
            if (Instant.now().isBefore(deadline)) {
                throw new BusinessException(BusinessExceptionReason.DELIVERY_IN_PROGRESS);
            }
        }

        List<ItemToSend> items = purchase.getProduct().getItems().stream()
                .map(pi -> new ItemToSend(pi.getItem().getMaterial(), pi.getAmount()))
                .toList();
        List<PrivilegeToSend> privileges = purchase.getProduct().getPrivileges().stream()
                .map(pp -> new PrivilegeToSend(pp.getPrivilege().getType(),pp.getDurationDays() == null ? null : Duration.ofDays(pp.getDurationDays()).toSeconds()))
                .toList();

        purchase.setClaimed_at(Instant.now());
        purchase.setStatus(Purchase.PurchaseStatus.CLAIMED);
        purchaseRepository.save(purchase);
        return new ClaimResponse(purchase.getId(), items, privileges);
    }
    public void close(PurchaseController.ClosePurchase closePurchase) {
        Purchase purchase = purchaseRepository.findById(closePurchase.id())
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.PURCHASE_NOT_FOUND));
        if(purchase.getStatus() == Purchase.PurchaseStatus.CLAIMED){
            if (closePurchase.status() == PurchaseController.ClosePurchase.CloseStatus.SUCCESS) {
                purchase.setStatus(Purchase.PurchaseStatus.CLOSED);
                purchase.setClosed_at(Instant.now());
                purchase.setCode(null);
            }
            else{
                purchase.setStatus(Purchase.PurchaseStatus.OPEN);
            }
        }
    }
    public record ItemToSend(String material, int amount) {}
    public record PrivilegeToSend(String type, Long durationSeconds) {

    }
    public record ClaimRequest(UUID player_uuid, String code) {}
    public record ClaimResponse(Long id, List<ClaimService.ItemToSend> items, List<ClaimService.PrivilegeToSend> privileges) {}
}
