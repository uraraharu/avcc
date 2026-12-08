package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.acc.api.jeu.JeuResponse;
import java.time.LocalDate;
import java.util.UUID;

/** Élément de la liste des tournois : id, nom, jeu pratiqué et état. */
public record TournoiResume(
        UUID id,
        String nom,
        JeuResponse jeu,
        boolean actif,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateFin) {

    public static TournoiResume de(Tournoi tournoi) {
        return new TournoiResume(tournoi.getId(), tournoi.getNom(), JeuResponse.de(tournoi.getJeu()),
                tournoi.isActif(), tournoi.getDateDebut(), tournoi.getDateFin());
    }
}
