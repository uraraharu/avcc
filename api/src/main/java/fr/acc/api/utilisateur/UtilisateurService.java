package fr.acc.api.utilisateur;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Comptes utilisateurs, stockés dans Keycloak. Lecture : tout utilisateur connecté. Modification du profil et du
 * mot de passe : l'utilisateur lui-même ({@code sub} du jeton) ou un administrateur.
 */
@Service
public class UtilisateurService {

    private static final String AUTORITE_ADMIN = "ROLE_ADMIN";

    private final KeycloakAdminClient keycloak;

    public UtilisateurService(KeycloakAdminClient keycloak) {
        this.keycloak = keycloak;
    }

    public UtilisateurResponse obtenir(UUID id) {
        return UtilisateurResponse.de(keycloak.lire(id));
    }

    public UtilisateurResponse modifier(UUID id, ModifierUtilisateurRequest requete, Authentication auteur) {
        verifierProprietaireOuAdmin(id, auteur);
        Map<String, Object> actuel = keycloak.lire(id);
        if (requete.email() == null && requete.nom() == null) {
            return UtilisateurResponse.de(actuel);
        }
        // Copie complète : l'API Keycloak remplace l'utilisateur, les champs non envoyés seraient perdus
        Map<String, Object> modifie = new LinkedHashMap<>(actuel);
        if (requete.email() != null) {
            modifie.put("email", requete.email().trim());
        }
        if (requete.nom() != null) {
            modifie.put("firstName", requete.nom().trim());
            modifie.put("lastName", "");
        }
        keycloak.modifier(id, modifie);
        return UtilisateurResponse.de(modifie);
    }

    public void changerMotDePasse(UUID id, ModifierMotDePasseRequest requete, Authentication auteur) {
        verifierProprietaireOuAdmin(id, auteur);
        keycloak.changerMotDePasse(id, requete.motDePasse());
    }

    private static void verifierProprietaireOuAdmin(UUID id, Authentication auteur) {
        boolean admin = auteur.getAuthorities().stream().anyMatch(a -> AUTORITE_ADMIN.equals(a.getAuthority()));
        if (!admin && !id.toString().equals(auteur.getName())) {
            throw new AccessDeniedException("Accès refusé");
        }
    }
}
