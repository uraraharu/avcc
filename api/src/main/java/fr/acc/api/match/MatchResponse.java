package fr.acc.api.match;

import java.util.List;
import java.util.UUID;

/** Match : équipes qui s'affrontent et leurs scores respectifs. */
public record MatchResponse(UUID id, UUID tournoiId, UUID roundId, int numero, List<ScoreEquipe> scores) {

    public MatchResponse {
        scores = List.copyOf(scores);
    }

    public static MatchResponse de(Match match) {
        return new MatchResponse(match.getId(), match.getRound().getTournoiId(), match.getRound().getId(),
                match.getNumero(), match.getScores());
    }
}
