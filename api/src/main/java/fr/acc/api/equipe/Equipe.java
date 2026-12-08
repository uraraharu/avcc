package fr.acc.api.equipe;

import java.util.List;
import java.util.stream.Stream;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Équipe inscrite à un tournoi (n'existe pas en dehors). {@code points} est le total de points de
 * classement remportés lors du tournoi, distinct des scores de match.
 */
@Document("equipes")
public record Equipe(
        @Id String id,
        @Indexed String tournoiId,
        String nom,
        String imageUrl,
        int points,
        @Indexed List<String> joueurIds) {

    public Equipe {
        joueurIds = joueurIds == null ? List.of() : List.copyOf(joueurIds);
    }

    public Equipe avecInfos(String nouveauNom, String nouvelleImageUrl) {
        return new Equipe(id, tournoiId, nouveauNom, nouvelleImageUrl, points, joueurIds);
    }

    public Equipe avecJoueur(String joueurId) {
        if (joueurIds.contains(joueurId)) {
            return this;
        }
        return new Equipe(id, tournoiId, nom, imageUrl, points,
                Stream.concat(joueurIds.stream(), Stream.of(joueurId)).toList());
    }

    public Equipe sansJoueur(String joueurId) {
        return new Equipe(id, tournoiId, nom, imageUrl, points,
                joueurIds.stream().filter(j -> !j.equals(joueurId)).toList());
    }
}
