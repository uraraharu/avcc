package fr.acc.api.match;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.UUID;

/** Score d'une équipe dans un match (distinct des points de classement de l'équipe). */
@Embeddable
public record ScoreEquipe(@Column(name = "equipe_id") UUID equipeId, int score) {
}
