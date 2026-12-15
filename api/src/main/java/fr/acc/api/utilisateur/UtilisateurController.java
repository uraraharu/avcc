package fr.acc.api.utilisateur;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gestion des utilisateurs (comptes Keycloak) ; l'identifiant est le {@code sub} du jeton. */
@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/{id}")
    public UtilisateurResponse obtenir(@PathVariable UUID id) {
        return utilisateurService.obtenir(id);
    }

    @PatchMapping("/{id}")
    public UtilisateurResponse modifier(@PathVariable UUID id, @Valid @RequestBody ModifierUtilisateurRequest requete,
                                       Authentication auteur) {
        return utilisateurService.modifier(id, requete, auteur);
    }

    @PutMapping("/{id}/mot-de-passe")
    public MessageResponse changerMotDePasse(@PathVariable UUID id,
                                             @Valid @RequestBody ModifierMotDePasseRequest requete,
                                             Authentication auteur) {
        utilisateurService.changerMotDePasse(id, requete, auteur);
        return new MessageResponse("Mot de passe modifié");
    }
}
