package fr.acc.api.equipe;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
import java.util.List;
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
    public List<Equipe> lister(@PathVariable String tournoiId) {
        return equipeService.lister(tournoiId);
    }

    @GetMapping("/{equipeId}")
    public Equipe obtenir(@PathVariable String tournoiId, @PathVariable String equipeId) {
        return equipeService.obtenir(tournoiId, equipeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipe creer(@PathVariable String tournoiId, @Valid @RequestBody EquipeRequest requete) {
        return equipeService.creer(tournoiId, requete);
    }

    @PatchMapping("/{equipeId}")
    public Equipe modifier(@PathVariable String tournoiId, @PathVariable String equipeId,
                           @Valid @RequestBody EquipeRequest requete) {
        return equipeService.modifier(tournoiId, equipeId, requete);
    }

    @DeleteMapping("/{equipeId}")
    public MessageResponse supprimer(@PathVariable String tournoiId, @PathVariable String equipeId) {
        equipeService.supprimer(tournoiId, equipeId);
        return new MessageResponse("Équipe retirée du tournoi");
    }

    @PostMapping("/{equipeId}/joueurs/{joueurId}")
    public Equipe ajouterJoueur(@PathVariable String tournoiId, @PathVariable String equipeId,
                                @PathVariable String joueurId) {
        return equipeService.ajouterJoueur(tournoiId, equipeId, joueurId);
    }

    @DeleteMapping("/{equipeId}/joueurs/{joueurId}")
    public Equipe retirerJoueur(@PathVariable String tournoiId, @PathVariable String equipeId,
                                @PathVariable String joueurId) {
        return equipeService.retirerJoueur(tournoiId, equipeId, joueurId);
    }

    /** Attribue les points d'un évènement du jeu (ex. : victoire = 3 pts) au classement de l'équipe. */
    @PostMapping("/{equipeId}/evenements/{evenementId}")
    public Equipe attribuerEvenement(@PathVariable String tournoiId, @PathVariable String equipeId,
                                     @PathVariable String evenementId) {
        return equipeService.attribuerEvenement(tournoiId, equipeId, evenementId);
    }
}
