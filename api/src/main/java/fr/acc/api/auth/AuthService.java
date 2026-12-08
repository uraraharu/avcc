package fr.acc.api.auth;

import fr.acc.api.common.ConflitException;
import fr.acc.api.config.AppProperties;
import fr.acc.api.utilisateur.Utilisateur;
import fr.acc.api.utilisateur.UtilisateurService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

/**
 * Authentification par session : en cas de succès, l'authentification est stockée dans la session HTTP
 * (persistée dans MongoDB via Spring Session). Le cookie de session devient le jeton d'authentification.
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
    public Utilisateur connecter(ConnexionRequest requete, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(requete.email(), requete.motDePasse()));
        stockerEnSession(authentication, request, response);
        return utilisateurService.obtenir(authentication.getName());
    }

    /** Le contrat d'API impose un 401 en cas d'échec (inscriptions fermées, e-mail déjà utilisé). */
    public Utilisateur inscrire(InscriptionRequest requete, HttpServletRequest request, HttpServletResponse response) {
        if (!properties.inscriptionsOuvertes()) {
            throw new BadCredentialsException("Les inscriptions sont fermées");
        }
        Utilisateur cree;
        try {
            cree = utilisateurService.creer(requete.email(), requete.motDePasse(), requete.nom());
        } catch (ConflitException e) {
            throw new BadCredentialsException(e.getMessage(), e);
        }
        UserDetails details = UtilisateurDetailsService.versUserDetails(cree);
        stockerEnSession(UsernamePasswordAuthenticationToken.authenticated(
                details.getUsername(), null, details.getAuthorities()), request, response);
        return cree;
    }

    public Utilisateur utilisateurCourant(Authentication authentication) {
        return utilisateurService.obtenir(authentication.getName());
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
