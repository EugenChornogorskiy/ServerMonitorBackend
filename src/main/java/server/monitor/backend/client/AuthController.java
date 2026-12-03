package server.monitor.backend.client;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.services.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }
    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal OidcUser oidcUser) {
        return authService.getMe(oidcUser);
    }
    public record AuthResponse(String username, String email, String role){}
}
