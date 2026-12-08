package fr.acc.api.auth;

import fr.acc.api.common.MessageResponse;
import fr.acc.api.utilisateur.UtilisateurResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 200 + utilisateur si succès, 401 sinon. */
    @PostMapping("/connexion")
    public UtilisateurResponse connexion(@Valid @RequestBody ConnexionRequest requete,
                                         HttpServletRequest request, HttpServletResponse response) {
        return UtilisateurResponse.de(authService.connecter(requete, request, response));
    }

    /** 201 + utilisateur si succès, 401 sinon. */
    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse inscription(@Valid @RequestBody InscriptionRequest requete,
                                           HttpServletRequest request, HttpServletResponse response) {
        return UtilisateurResponse.de(authService.inscrire(requete, request, response));
    }

    @GetMapping("/moi")
    public UtilisateurResponse moi(Authentication authentication) {
        return UtilisateurResponse.de(authService.utilisateurCourant(authentication));
    }

    @PostMapping("/deconnexion")
    public MessageResponse deconnexion(HttpServletRequest request, HttpServletResponse response,
                                       Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return new MessageResponse("Déconnecté");
    }
}
