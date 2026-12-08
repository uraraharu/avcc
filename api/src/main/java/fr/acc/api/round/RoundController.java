package fr.acc.api.round;

import fr.acc.api.tournoi.TournoiResponse;
import fr.acc.api.tournoi.TournoiService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tournois/{tournoiId}/rounds")
public class RoundController {

    private final RoundService roundService;
    private final TournoiService tournoiService;

    public RoundController(RoundService roundService, TournoiService tournoiService) {
        this.roundService = roundService;
        this.tournoiService = tournoiService;
    }

    @GetMapping
    public List<RoundResponse> lister(@PathVariable UUID tournoiId) {
        return roundService.lister(tournoiId);
    }

    @GetMapping("/{roundId}")
    public RoundResponse obtenir(@PathVariable UUID tournoiId, @PathVariable UUID roundId) {
        return roundService.obtenir(tournoiId, roundId);
    }

    /** Corps : tableau JSON [{ "id": "...", "numero": 1 }, ...]. Renvoie le tournoi mis à jour. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TournoiResponse creer(@PathVariable UUID tournoiId,
                                 @RequestBody @NotEmpty List<@Valid CreerRoundRequest> requetes) {
        roundService.creer(tournoiId, requetes);
        return tournoiService.obtenir(tournoiId);
    }

    @DeleteMapping("/{roundId}")
    public TournoiResponse supprimer(@PathVariable UUID tournoiId, @PathVariable UUID roundId) {
        roundService.supprimer(tournoiId, roundId);
        return tournoiService.obtenir(tournoiId);
    }
}
