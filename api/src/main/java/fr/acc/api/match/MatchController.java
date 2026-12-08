package fr.acc.api.match;

import fr.acc.api.common.MessageResponse;
import fr.acc.api.round.RoundResponse;
import fr.acc.api.round.RoundService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Matchs : consultation par tournoi, création/suppression par round, saisie des scores. */
@RestController
public class MatchController {

    private final MatchService matchService;
    private final RoundService roundService;

    public MatchController(MatchService matchService, RoundService roundService) {
        this.matchService = matchService;
        this.roundService = roundService;
    }

    @GetMapping("/api/tournois/{tournoiId}/matchs")
    public List<Match> lister(@PathVariable String tournoiId) {
        return matchService.lister(tournoiId);
    }

    @GetMapping("/api/tournois/{tournoiId}/matchs/{matchId}")
    public Match obtenir(@PathVariable String tournoiId, @PathVariable String matchId) {
        return matchService.obtenir(tournoiId, matchId);
    }

    @PutMapping("/api/tournois/{tournoiId}/matchs/{matchId}/scores/{equipeId}")
    public MessageResponse modifierScore(@PathVariable String tournoiId, @PathVariable String matchId,
                                         @PathVariable String equipeId, @Valid @RequestBody ScoreRequest requete) {
        matchService.modifierScore(tournoiId, matchId, equipeId, requete.score());
        return new MessageResponse("Score mis à jour");
    }

    /** Crée un match dans le round ; renvoie le round avec la liste des matchs à jour. */
    @PostMapping("/api/rounds/{roundId}/matchs")
    @ResponseStatus(HttpStatus.CREATED)
    public RoundResponse creer(@PathVariable String roundId, @Valid @RequestBody CreerMatchRequest requete) {
        return roundService.versResponse(matchService.creer(roundId, List.of(requete)));
    }

    /** Crée un ensemble de matchs (tableau JSON) dans le round. */
    @PostMapping("/api/rounds/{roundId}/matchs/lot")
    @ResponseStatus(HttpStatus.CREATED)
    public RoundResponse creerLot(@PathVariable String roundId,
                                  @RequestBody @NotEmpty List<@Valid CreerMatchRequest> requetes) {
        return roundService.versResponse(matchService.creer(roundId, requetes));
    }

    @DeleteMapping("/api/rounds/{roundId}/matchs/{matchId}")
    public RoundResponse supprimer(@PathVariable String roundId, @PathVariable String matchId) {
        return roundService.versResponse(matchService.supprimer(roundId, matchId));
    }
}
