package fr.acc.api.utilisateur;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gestion des utilisateurs (réservée aux administrateurs connectés, voir SecurityConfig). */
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
    public UtilisateurResponse modifier(@PathVariable UUID id, @Valid @RequestBody ModifierUtilisateurRequest requete) {
        return utilisateurService.modifier(id, requete);
    }

    @PutMapping("/{id}/mot-de-passe")
    public MessageResponse modifierMotDePasse(@PathVariable UUID id,
                                              @Valid @RequestBody ModifierMotDePasseRequest requete) {
        utilisateurService.modifierMotDePasse(id, requete.motDePasse());
        return new MessageResponse("Mot de passe mis à jour");
    }
}
