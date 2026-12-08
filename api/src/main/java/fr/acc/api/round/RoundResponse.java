package fr.acc.api.round;

import java.util.List;

/** Round : id, numéro, nom affichable et identifiants des matchs qui le composent. */
public record RoundResponse(String id, String tournoiId, int numero, String nom, List<String> matchIds) {

    public RoundResponse {
        matchIds = List.copyOf(matchIds);
    }

    public static RoundResponse de(Round round, List<String> matchIds) {
        return new RoundResponse(round.id(), round.tournoiId(), round.numero(), "Round " + round.numero(), matchIds);
    }
}
