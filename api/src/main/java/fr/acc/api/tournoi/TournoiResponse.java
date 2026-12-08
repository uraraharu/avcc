package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.acc.api.jeu.Jeu;
import fr.acc.api.round.RoundResponse;
import java.time.LocalDate;
import java.util.List;

/** Détail d'un tournoi, avec son jeu et ses rounds. */
public record TournoiResponse(
        String id,
        String nom,
        boolean actif,
        @JsonFormat(pattern = FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = FORMAT_DATE) LocalDate dateFin,
        int nombreEquipes,
        Jeu jeu,
        List<RoundResponse> rounds) {

    public static final String FORMAT_DATE = "dd/MM/yyyy";

    public TournoiResponse {
        rounds = List.copyOf(rounds);
    }

    public static TournoiResponse de(Tournoi tournoi, Jeu jeu, List<RoundResponse> rounds) {
        return new TournoiResponse(tournoi.id(), tournoi.nom(), tournoi.actif(), tournoi.dateDebut(),
                tournoi.dateFin(), tournoi.nombreEquipes(), jeu, rounds);
    }
}
