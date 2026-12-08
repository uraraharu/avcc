package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.acc.api.jeu.Jeu;
import java.time.LocalDate;

/** Élément de la liste des tournois : id, nom, jeu pratiqué et état. */
public record TournoiResume(
        String id,
        String nom,
        Jeu jeu,
        boolean actif,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateFin) {

    public static TournoiResume de(Tournoi tournoi, Jeu jeu) {
        return new TournoiResume(tournoi.id(), tournoi.nom(), jeu, tournoi.actif(),
                tournoi.dateDebut(), tournoi.dateFin());
    }
}
