package server.monitor.backend.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.services.ClaimService;
import server.monitor.backend.task.TaskManager;

import java.util.UUID;

@RestController
@RequestMapping("/purchase")
public class PurchaseController {
    public Printer printer;
    public TaskManager taskManager;
    private final ClaimService claimService;
    public PurchaseController(Printer printer, TaskManager taskManager, ClaimService claimService) {
        this.taskManager = taskManager;
        this.printer = printer;
        this.claimService = claimService;
    }

    @GetMapping("/get")
    public ClaimService.ClaimResponse getPurchase(@Valid @RequestParam @NotNull UUID id, @RequestParam @NotBlank String code) {
        System.out.println("GET PURCHASE RECEIVED, id: " + id + ", code: " + code);
        return claimService.claim(new ClaimService.ClaimRequest(id, code));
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

}
