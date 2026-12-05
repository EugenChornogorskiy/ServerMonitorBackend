package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.services.ClaimService;
import server.monitor.backend.services.PurchaseService;
import server.monitor.backend.services.TaskService;

import java.util.UUID;

@RestController
@RequestMapping("/purchase")
public class PurchaseController {
    public Printer printer;
    public TaskService taskManager;
    private final ClaimService claimService;
    private final PurchaseService purchaseService;
    public PurchaseController(Printer printer, TaskService taskManager, ClaimService claimService,PurchaseService purchaseService) {
        this.taskManager = taskManager;
        this.printer = printer;
        this.claimService = claimService;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/get")
    public ClaimService.ClaimResponse getPurchase(@Valid @RequestParam @NotNull UUID id, @RequestParam @NotBlank String code) {
        System.out.println("GET PURCHASE RECEIVED, id: " + id + ", code: " + code);
        return claimService.claim(new ClaimService.ClaimRequest(id, code));
    }
    @PostMapping("/create")
    public void createPurchase(@Valid @RequestBody CreatePurchase body, @AuthenticationPrincipal OidcUser oidcUser) {
        purchaseService.createPurchase(body,oidcUser.getSubject());
    }
    @PostMapping("/close")
    public void closePurchase(@Valid @RequestBody ClosePurchase body) {
        System.out.println("CLAIM CLOSE RECEIVED, body: " + body.toString());
        claimService.close(body);
    }
    public record ClosePurchase(@NotNull Long id, @NotNull CloseStatus status){
        public enum CloseStatus {
            SUCCESS,
            FAILURE
        }
    }
    public record CreatePurchase(long productId){
    }

}
