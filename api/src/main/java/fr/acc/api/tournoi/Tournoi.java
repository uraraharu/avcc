package fr.acc.api.tournoi;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Compétition autour d'un jeu. Les équipes, rounds et matchs référencent le tournoi par son id. */
@Document("tournois")
public record Tournoi(
        @Id String id,
        String nom,
        boolean actif,
        LocalDate dateDebut,
        LocalDate dateFin,
        @Indexed String jeuId,
        int nombreEquipes) {
}
