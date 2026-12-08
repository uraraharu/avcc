package fr.acc.api.jeu;

import java.util.List;
import java.util.Optional;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Jeu pratiqué lors d'un tournoi, avec ses évènements rapportant des points (spécifiques au jeu). */
@Document("jeux")
public record Jeu(@Id String id, String titre, String imageUrl, List<Evenement> evenements) {

    public Jeu {
        evenements = evenements == null ? List.of() : List.copyOf(evenements);
    }

    public Optional<Evenement> evenement(String evenementId) {
        return evenements.stream().filter(e -> e.id().equals(evenementId)).findFirst();
    }
}
