package server.monitor.backend.controllers;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.Printer;
import server.monitor.backend.models.ProductPrivilegeToSend;
import server.monitor.backend.services.PrivilegeService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.util.List;

@RestController
@RequestMapping("/privilege")
public class PrivilegeController {
    public Printer printer;
    private final PrivilegeService privilegeService;
    public PrivilegeController(Printer printer, PrivilegeService privilegeService) {
        this.printer = printer;
        this.privilegeService = privilegeService;
    }
    @GetMapping("/product/{id}")
    public ResponseDto<List<ProductPrivilegeToSend>> getPrivilegeByProduct(@PathVariable long id) {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", privilegeService.getPrivilegeByProduct(id));
    }
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ResponseDto<Void> createPrivilege(@RequestBody CreatePrivilege body) {
        privilegeService.createPrivilege(body);
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully created", null);
    }
    public record CreatePrivilege(@NotBlank String name, String description, @NotBlank String type){}
}
