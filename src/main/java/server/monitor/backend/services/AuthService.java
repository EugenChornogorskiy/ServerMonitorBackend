package server.monitor.backend.services;

import jakarta.transaction.Transactional;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.AuthController;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;



@Service
public class AuthService {
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;
    public AuthService(UserRepository userRepository,CodeGenerator codeGenerator){
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
    }

    @Transactional
    public void syncFromKeycloak(OidcUser oidcUser) {
        User user = userRepository.findByKeycloakId(oidcUser.getSubject())
                .orElseGet(() -> {
                    User u = new User();
                    u.setKeycloakId(oidcUser.getSubject());
                    u.setCode(codeGenerator.generate());
                    return u;
                });
        user.setUsername(oidcUser.getPreferredUsername());
        user.setEmail(oidcUser.getEmail());
        userRepository.save(user);
    }

    public AuthController.AuthResponse getMe(OidcUser oidcUser) {
        User user =  userRepository.findByKeycloakId(oidcUser.getSubject()).orElseThrow();
        boolean isAdmin = oidcUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return new AuthController.AuthResponse(user.getUsername(), user.getEmail(), isAdmin ? "ADMIN" : "PLAYER");
    }
}
