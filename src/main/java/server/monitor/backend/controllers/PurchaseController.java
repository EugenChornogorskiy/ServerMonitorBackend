package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.db.products.Product;
import server.monitor.backend.db.purchases.Purchase;
import server.monitor.backend.db.users.User;
import server.monitor.backend.models.ProductToSend;
import server.monitor.backend.models.PurchaseToSend;
import server.monitor.backend.services.ClaimService;
import server.monitor.backend.services.PurchaseService;
import server.monitor.backend.services.TaskService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/purchase")
public class PurchaseController {
    private final ClaimService claimService;
    private final PurchaseService purchaseService;
    public PurchaseController(ClaimService claimService,PurchaseService purchaseService) {
        this.claimService = claimService;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/get")
    public ResponseDto<ClaimService.ClaimResponse> getPurchase(@Valid @RequestParam @NotNull UUID id, @RequestParam @NotBlank String code) {
        System.out.println("GET PURCHASE RECEIVED, id: " + id + ", code: " + code);
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", claimService.claim(new ClaimService.ClaimRequest(id, code)));
    }
    @GetMapping("/user")
    public ResponseDto<List<PurchaseToSend>> getPurchasesByUser(@AuthenticationPrincipal OidcUser oidcUser) {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", purchaseService.getPurchasesByUser(oidcUser.getSubject()));
    }
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/create")
    public ResponseDto<Void> createPurchase(@Valid @RequestBody CreatePurchase body, @AuthenticationPrincipal OidcUser oidcUser) {
        purchaseService.createPurchase(body,oidcUser.getSubject());
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", null);
    }
    @PatchMapping("/close")
    public ResponseDto<Void> closePurchase(@Valid @RequestBody ClosePurchase body) {
        System.out.println("CLAIM CLOSE RECEIVED, body: " + body.toString());
        claimService.close(body);
        return new ResponseDto<>(
                SuccessCode.RESOURCE_UPDATED, "Successfully updated", null);
    }
    @GetMapping("/all")
    public ResponseDto<List<PurchaseToSend>> getAllPurchases() {
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", purchaseService.getAll());
    }
    public record ClosePurchase(long id, @NotNull(message = "Invalid close status") CloseStatus status){
        public enum CloseStatus {
            SUCCESS,
            FAILURE
        }
    }
    public record CreatePurchase(long productId){
    }
}
