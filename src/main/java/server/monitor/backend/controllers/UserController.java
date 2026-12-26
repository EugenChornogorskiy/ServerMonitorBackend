package server.monitor.backend.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import server.monitor.backend.*;
import server.monitor.backend.db.users.User;
import server.monitor.backend.services.UserService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.util.List;


@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;

    }

    @GetMapping("/profile")
    public ResponseDto<Profile> getUserProfile(@AuthenticationPrincipal OidcUser oidcUser) {
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", userService.getProfile(oidcUser.getSubject()));
    }

    @GetMapping("/all")
    public ResponseDto<List<User>> getAllUsers() {
        return new ResponseDto<>(
                SuccessCode.RESOURCE_CREATED, "Successfully created", userService.getAll());
    }
    public record Profile(String username, String email, Long moneySpend, String nickname){}
}
