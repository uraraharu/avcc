package fr.acc.api.equipe;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tournois/{tournoiId}/equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @GetMapping
    public List<EquipeResponse> lister(@PathVariable UUID tournoiId) {
        return equipeService.lister(tournoiId);
    }

    @GetMapping("/{equipeId}")
    public EquipeResponse obtenir(@PathVariable UUID tournoiId, @PathVariable UUID equipeId) {
        return equipeService.obtenir(tournoiId, equipeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeResponse creer(@PathVariable UUID tournoiId, @Valid @RequestBody EquipeRequest requete) {
        return equipeService.creer(tournoiId, requete);
    }

    @PatchMapping("/{equipeId}")
    public EquipeResponse modifier(@PathVariable UUID tournoiId, @PathVariable UUID equipeId,
                                   @Valid @RequestBody EquipeRequest requete) {
        return equipeService.modifier(tournoiId, equipeId, requete);
    }

    @DeleteMapping("/{equipeId}")
    public MessageResponse supprimer(@PathVariable UUID tournoiId, @PathVariable UUID equipeId) {
        equipeService.supprimer(tournoiId, equipeId);
        return new MessageResponse("Équipe retirée du tournoi");
    }

    @PostMapping("/{equipeId}/joueurs/{joueurId}")
    public EquipeResponse ajouterJoueur(@PathVariable UUID tournoiId, @PathVariable UUID equipeId,
                                        @PathVariable UUID joueurId) {
        return equipeService.ajouterJoueur(tournoiId, equipeId, joueurId);
    }

    @DeleteMapping("/{equipeId}/joueurs/{joueurId}")
    public EquipeResponse retirerJoueur(@PathVariable UUID tournoiId, @PathVariable UUID equipeId,
                                        @PathVariable UUID joueurId) {
        return equipeService.retirerJoueur(tournoiId, equipeId, joueurId);
    }

    /** Attribue les points d'un évènement du jeu (ex. : victoire = 3 pts) au classement de l'équipe. */
    @PostMapping("/{equipeId}/evenements/{evenementId}")
    public EquipeResponse attribuerEvenement(@PathVariable UUID tournoiId, @PathVariable UUID equipeId,
                                             @PathVariable UUID evenementId) {
        return equipeService.attribuerEvenement(tournoiId, equipeId, evenementId);
    }
}
