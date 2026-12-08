package fr.acc.api.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * La connexion, l'inscription et la déconnexion sont gérées par Keycloak (OpenID Connect, côté front).
 * L'API ne fait que valider le jeton d'accès reçu dans l'en-tête {@code Authorization: Bearer}.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/moi")
    public UtilisateurCourantResponse moi(@AuthenticationPrincipal Jwt jwt) {
        return UtilisateurCourantResponse.de(jwt);
    }
}
