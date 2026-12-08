package fr.acc.api.utilisateur;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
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
    public UtilisateurResponse obtenir(@PathVariable String id) {
        return UtilisateurResponse.de(utilisateurService.obtenir(id));
    }

    @PatchMapping("/{id}")
    public UtilisateurResponse modifier(@PathVariable String id,
                                        @Valid @RequestBody ModifierUtilisateurRequest requete) {
        return UtilisateurResponse.de(utilisateurService.modifier(id, requete));
    }

    @PutMapping("/{id}/mot-de-passe")
    public MessageResponse modifierMotDePasse(@PathVariable String id,
                                              @Valid @RequestBody ModifierMotDePasseRequest requete) {
        utilisateurService.modifierMotDePasse(id, requete.motDePasse());
        return new MessageResponse("Mot de passe mis à jour");
    }
}
