package fr.acc.api.match;

/** Score d'une équipe dans un match (distinct des points de classement de l'équipe). */
public record ScoreEquipe(String equipeId, int score) {
}
