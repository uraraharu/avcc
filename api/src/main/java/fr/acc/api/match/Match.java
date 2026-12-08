package fr.acc.api.match;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Match d'un round : chaque équipe participante a son score, stocké dans {@code scores}. */
@Document("matchs")
public record Match(
        @Id String id,
        @Indexed String tournoiId,
        @Indexed String roundId,
        int numero,
        List<ScoreEquipe> scores) {

    public Match {
        scores = scores == null ? List.of() : List.copyOf(scores);
    }

    public boolean contientEquipe(String equipeId) {
        return scores.stream().anyMatch(s -> s.equipeId().equals(equipeId));
    }
}
