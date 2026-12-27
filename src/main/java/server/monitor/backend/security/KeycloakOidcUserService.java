package server.monitor.backend.security;

import org.jspecify.annotations.NonNull;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import server.monitor.backend.services.AuthService;

@Service
public class KeycloakOidcUserService extends OidcUserService {

    private final AuthService authService;

    public KeycloakOidcUserService(AuthService userService) {
        this.authService = userService;
    }

    @Override
    public OidcUser loadUser(@NonNull OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(request);
        authService.syncFromKeycloak(oidcUser);
        return oidcUser;
    }
}
