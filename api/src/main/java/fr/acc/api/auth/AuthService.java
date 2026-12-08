package fr.acc.api.auth;

import fr.acc.api.common.ConflitException;
import fr.acc.api.config.AppProperties;
import fr.acc.api.utilisateur.UtilisateurResponse;
import fr.acc.api.utilisateur.UtilisateurService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

/**
 * Authentification par session : en cas de succès, l'authentification est stockée dans la session HTTP
 * (persistée en base via Spring Session JDBC). Le cookie de session devient le jeton d'authentification.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UtilisateurService utilisateurService;
    private final AppProperties properties;

    public AuthService(AuthenticationManager authenticationManager,
                       SecurityContextRepository securityContextRepository,
                       UtilisateurService utilisateurService,
                       AppProperties properties) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.utilisateurService = utilisateurService;
        this.properties = properties;
    }

    /** Vérifie les identifiants ; lève une AuthenticationException (→ 401) si invalides. */
    public UtilisateurResponse connecter(ConnexionRequest requete, HttpServletRequest request,
                                        HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(requete.email(), requete.motDePasse()));
        stockerEnSession(authentication, request, response);
        return utilisateurCourant(authentication);
    }

    /** Le contrat d'API impose un 401 en cas d'échec (inscriptions fermées, e-mail déjà utilisé). */
    public UtilisateurResponse inscrire(InscriptionRequest requete, HttpServletRequest request,
                                       HttpServletResponse response) {
        if (!properties.inscriptionsOuvertes()) {
            throw new BadCredentialsException("Les inscriptions sont fermées");
        }
        UtilisateurResponse cree;
        try {
            cree = utilisateurService.creer(requete.email(), requete.motDePasse(), requete.nom());
        } catch (ConflitException e) {
            throw new BadCredentialsException(e.getMessage(), e);
        }
        stockerEnSession(UsernamePasswordAuthenticationToken.authenticated(
                cree.id().toString(), null, UtilisateurDetailsService.ROLES_ADMIN), request, response);
        return cree;
    }

    public UtilisateurResponse utilisateurCourant(Authentication authentication) {
        return utilisateurService.obtenir(UtilisateurDetailsService.idUtilisateur(authentication.getName()));
    }

    private void stockerEnSession(Authentication authentication,
                                  HttpServletRequest request, HttpServletResponse response) {
        // Protection contre la fixation de session : nouvel identifiant après authentification.
        request.getSession(true);
        request.changeSessionId();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
