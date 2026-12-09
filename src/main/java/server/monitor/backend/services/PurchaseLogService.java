package server.monitor.backend.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import server.monitor.backend.db.purchaseLog.PurchaseLog;
import server.monitor.backend.db.purchaseLog.PurchaseLogRepository;

@Service
public class PurchaseLogService {
    private final PurchaseLogRepository purchaseLogRepository;

    public PurchaseLogService(PurchaseLogRepository purchaseLogRepository) {
        this.purchaseLogRepository = purchaseLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAttempt(String userKeycloakId, long productId) {
        purchaseLogRepository.save(new PurchaseLog(userKeycloakId, productId));
    }
}