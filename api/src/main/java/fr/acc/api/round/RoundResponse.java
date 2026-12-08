package fr.acc.api.round;

import fr.acc.api.match.Match;
import java.util.List;
import java.util.UUID;

/** Round : id, numéro, nom affichable et identifiants des matchs qui le composent. */
public record RoundResponse(UUID id, UUID tournoiId, int numero, String nom, List<UUID> matchIds) {

    public RoundResponse {
        matchIds = List.copyOf(matchIds);
    }

    public static RoundResponse de(Round round) {
        return new RoundResponse(round.getId(), round.getTournoiId(), round.getNumero(),
                "Round " + round.getNumero(), round.getMatchs().stream().map(Match::getId).toList());
    }
}
