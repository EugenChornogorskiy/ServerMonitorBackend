package server.monitor.backend.controllers;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.services.AuthService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }
    @GetMapping("/me")
    public ResponseDto<AuthResponse> me(@AuthenticationPrincipal OidcUser oidcUser) {
        return new ResponseDto<>(
                SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", authService.getMe(oidcUser));
    }
    public record AuthResponse(String username, String email, String role){}
}
